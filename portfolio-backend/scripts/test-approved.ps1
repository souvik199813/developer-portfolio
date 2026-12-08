[CmdletBinding(PositionalBinding = $false)]
param(
    [Parameter(Mandatory)]
    [ValidateSet('11.21.2', '11.21.3')]
    [string] $Phase
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$ErrorView = 'NormalView'

# The manual workflow is documented in pom.xml. This launcher accepts only -Phase.
$argumentEnvironment = Get-ChildItem Env: | Where-Object {
    $_.Name -match '^(MAVEN_(ARGS|CONFIG|OPTS|BASE_DIR|PROJECTBASEDIR|SKIP_RC|CMD_LINE_ARGS|USER_HOME)|MVNW_REPOURL|JAVA_TOOL_OPTIONS|JDK_JAVA_OPTIONS|_JAVA_OPTIONS|JAVACMD)$'
}
if ($argumentEnvironment) {
    throw "Remove Maven/JVM overrides before using this launcher: $($argumentEnvironment.Name -join ', ')"
}

$root = Split-Path -Parent $PSScriptRoot
foreach ($configuration in '.mvn/maven.config', '.mvn/jvm.config', '.mvn/extensions.xml') {
    if (Test-Path -LiteralPath (Join-Path $root $configuration)) {
        throw "Unexpected Maven configuration: $configuration"
    }
}

$suite = @{
    'surefire' = [ordered]@{
        'security.TokenSecretsTests' = @('randomTokensHaveExpectedFormat', 'hashMatchesKnownSha256', 'bcryptByteLimitNotCharacterLimit')
        'service.EmailTemplateTests' = @('visitorTextIsEscapedAndNotReinterpreted', 'rejectsNonHttpResetLink', 'allTemplatesRender')
        'service.MediaFileValidationTests' = @('rejectsDisguisedFile', 'validImageIsDecodedAndReencoded', 'publicAccessOnlyRecognizesActualMediaFields')
    }
    'failsafe' = [ordered]@{
        'integration.FlywayMigrationIT' = @('freshDatabaseMatchesMigrationContract', 'upgradesFromV17WithoutChangingSeedData', 'invalidMigrationReportsFailureAndRollsBack')
        'repository.PostgresPersistenceIT' = @('commitsRepositoryLifecycleWithAuditingAndQueries', 'loadsLazyRelationshipsAndRoundTripsJsonb', 'rollsBackApplicationAndConstraintFailures', 'rejectsStaleUpdatesAndIncrementsVersion', 'enforcesRelationshipsAndCompositeKeys', 'advisoryLockIsExclusiveUntilTransactionEnds')
    }
}
$package = 'com.souvik.portfolio_backend'
$profiles = '-Papproved-11.21.2'
if ($Phase -eq '11.21.3') {
    $profiles += ',approved-11.21.3'
    $suite.surefire['security.JwtValidationUnitTest'] = @('issuesAndDecodesExpectedClaims', 'capsAccessExpiryAtSessionEnd', 'rejectsInvalidAndExpiredAccessTokens', 'requiresActiveAccountAndSession', 'rejectsIncorrectOrMissingClaims')
    $suite.failsafe['security.AuthenticationIT'] = @('logsInAndStoresOnlyRefreshDigest', 'rejectsInvalidCredentialsAndBodies', 'locksAccountAndPersistsConcurrentFailures', 'rotatesRefreshTokensAndRetainsAbsoluteExpiry', 'revokesFamilyAfterReuseAndConcurrentRotation', 'logsOutIdempotentlyAndRevokesAccess', 'changesPasswordAndRollsBackOnUnexpectedFailure', 'enforcesAuthenticationAndCurrentRole')
    $suite.surefire['security.JwtValidationUnitTest'] += @('rejectsUnsignedUnsupportedAndCorruptedTokens', 'rejectsNullAndMalformedIssuedAt')
    $suite.failsafe['security.AuthenticationIT'] += 'rejectsInvalidJwtFixturesThroughSecurityFilter'
}
$build = Join-Path $root "target/approved-$Phase"
$compiled = Join-Path $build 'test-classes'
$wrapper = Join-Path $root 'mvnw.cmd'

function Assert-ExactMembership($Actual, $Expected, $Description) {
    $actualList = @($Actual | Sort-Object -CaseSensitive)
    $expectedList = @($Expected | Sort-Object -CaseSensitive)
    if (($actualList -join '|') -cne ($expectedList -join '|')) {
        throw "$Description mismatch. Expected [$($expectedList -join ', ')], got [$($actualList -join ', ')]."
    }
}

Push-Location $root
$env:MAVEN_SKIP_RC = 'true'
try {
    & $wrapper $profiles clean test-compile
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    $allowed = @($suite.surefire.Keys) + @($suite.failsafe.Keys) + 'support.IsolatedTestEnvironment'
    $classes = Get-ChildItem -LiteralPath $compiled -Filter '*.class' -Recurse | ForEach-Object {
        $_.FullName.Substring($compiled.Length + 1) -replace '\.class$', '' -replace '[\\/]', '.'
    }
    $topLevelClasses = $classes | ForEach-Object { ($_ -split '\$', 2)[0] } | Sort-Object -Unique
    Assert-ExactMembership $topLevelClasses @($allowed | ForEach-Object { "$package.$_" }) 'Compiled classes'
    Write-Host 'Verified the approved compiled class allowlist before test execution.'

    if ($Phase -eq '11.21.3') {
        # Collect both reports even when a security assertion fails. Both goals
        # use the same clean, allowlisted test output inspected above.
        & $wrapper $profiles test
        $unitExit = $LASTEXITCODE
        & $wrapper $profiles failsafe:integration-test failsafe:verify
        $integrationExit = $LASTEXITCODE
        $mavenExit = $unitExit
        if ($mavenExit -eq 0) { $mavenExit = $integrationExit }
    } else {
        & $wrapper $profiles verify
        $mavenExit = $LASTEXITCODE
    }
    try {
        $unsuccessful = @()
        foreach ($plugin in 'surefire', 'failsafe') {
            $directory = Join-Path $build "$plugin-reports"
            $reports = @(Get-ChildItem -LiteralPath $directory -Filter 'TEST-*.xml' -ErrorAction SilentlyContinue)
            $expected = $suite[$plugin]
            Assert-ExactMembership $reports.Name @($expected.Keys | ForEach-Object { "TEST-$package.$_.xml" }) "$plugin reports"
            foreach ($report in $reports) {
                [xml] $result = Get-Content -Raw -LiteralPath $report.FullName
                $testSuite = $result.testsuite
                $cases = @($testSuite.testcase)
                $class = $report.BaseName.Substring(5)
                $methods = $expected[$class.Substring($package.Length + 1)]
                Assert-ExactMembership $cases.name $methods $class
                if ($testSuite.name -cne $class -or [int]$testSuite.tests -ne $methods.Count -or
                    [int]$testSuite.skipped -ne 0 -or [int]$testSuite.failures -ne 0 -or [int]$testSuite.errors -ne 0 -or
                    @($cases | Where-Object { $_.classname -cne $class -or $_.skipped -or $_.failure -or $_.error }).Count) {
                    $unsuccessful += $report.Name
                }
            }
        }
        Write-Host 'Verified exact Surefire and Failsafe report membership and all required test methods.'
        if ($unsuccessful.Count) {
            throw "Incomplete or unsuccessful execution in: $($unsuccessful -join ', ')."
        }
    } catch {
        if ($mavenExit -eq 0) { throw }
        Write-Warning $_.Exception.Message
    }
    exit $mavenExit
} finally {
    Remove-Item Env:MAVEN_SKIP_RC
    Pop-Location
}

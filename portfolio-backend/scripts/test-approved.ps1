[CmdletBinding(PositionalBinding = $false)]
param(
    [Parameter(Mandatory)]
    [ValidateSet('11.21.2', '11.21.3', '11.21.4', '11.21.5', '11.21.6', '11.21.7', '11.21.8', '11.21.9', '11.21.10', '11.21.11', '11.21.12', '11.21.13', '11.21.14', '11.21.15', '11.21.16', '11.21.17', '11.21.18')]
    [string] $Phase
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$ErrorView = 'NormalView'

# The manual workflow is documented in pom.xml. This launcher accepts only -Phase.
$argumentEnvironment = Get-ChildItem Env: | Where-Object {
    $_.Name -match '^(MAVEN_(ARGS|CONFIG|OPTS|BASE_DIR|PROJECTBASEDIR|SKIP_RC|CMD_LINE_ARGS|USER_HOME)|MVNW_REPOURL|JAVA_TOOL_OPTIONS|JDK_JAVA_OPTIONS|_JAVA_OPTIONS|JAVACMD|TESTCONTAINERS_.*|DOCKER_HOST|DOCKER_CONTEXT|SPRING_.*|PORTFOLIO_EMAIL_SMOKE_TEST)$'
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
$number = [int]($Phase.Split('.')[-1])
if ($number -eq 3 -or $number -ge 17) {
    $profiles += ',approved-11.21.3'
    $suite.surefire['security.JwtValidationUnitTest'] = @('issuesAndDecodesExpectedClaims', 'capsAccessExpiryAtSessionEnd', 'rejectsInvalidAndExpiredAccessTokens', 'requiresActiveAccountAndSession', 'rejectsIncorrectOrMissingClaims')
    $suite.failsafe['security.AuthenticationIT'] = @('logsInAndStoresOnlyRefreshDigest', 'rejectsInvalidCredentialsAndBodies', 'locksAccountAndPersistsConcurrentFailures', 'rotatesRefreshTokensAndRetainsAbsoluteExpiry', 'revokesFamilyAfterReuseAndConcurrentRotation', 'logsOutIdempotentlyAndRevokesAccess', 'changesPasswordAndRollsBackOnUnexpectedFailure', 'enforcesAuthenticationAndCurrentRole')
    $suite.surefire['security.JwtValidationUnitTest'] += @('rejectsUnsignedUnsupportedAndCorruptedTokens', 'rejectsNullAndMalformedIssuedAt')
    $suite.failsafe['security.AuthenticationIT'] += 'rejectsInvalidJwtFixturesThroughSecurityFilter'
}
# Each invocation has an exact XML name, including the index for parameterized cases.
if ($number -ge 4) {
    if ($number -lt 17) {
        $suite.failsafe = [ordered]@{}
        $profiles = "-Papproved-focused,approved-$Phase"
    } else {
        $profiles = "-Papproved-regression,approved-$Phase"
    }
    if ($number -eq 4 -or $number -ge 17) {
        $suite.failsafe['integration.AdministratorManagementIT'] = @(
            'listAndAuthorize',
            'createNormalizeAuditAndRejectDuplicates',
            'rejectInvalidFieldsAndRollBackInvitation',
            'changeAccessRevokesTokensAndGuardsVersion'
        )
    }
    if ($number -eq 5 -or $number -ge 17) {
        $suite.failsafe['integration.ContentApiIT'] = @(
            'profilesLifecycle',
            'profileLanguagesLifecycle',
            'socialLinksLifecycle',
            'skillGroupsLifecycle',
            'skillsLifecycle',
            'experiencesLifecycle',
            'experienceResponsibilitiesLifecycle',
            'experienceAchievementsLifecycle',
            'experienceTechnologiesLifecycle',
            'projectsLifecycle',
            'projectContributionsLifecycle',
            'projectTechnologiesLifecycle',
            'projectMediaLifecycle',
            'educationLifecycle',
            'certificationsLifecycle',
            'achievementsLifecycle',
            'blogPostsLifecycle',
            'blogTagsLifecycle',
            'resumesLifecycle',
            'websiteSettingsLifecycle',
            'rejectsDateAndUrlViolations',
            'metadataAndAudit',
            'analyticsRequirePublicationAndAggregate'
        )
    }
    if ($number -eq 6 -or $number -ge 17) {
        $suite.failsafe['integration.PublishingIT'] = @(
            'publicProjectionAndRepublishing',
            'rollbackPreservesPreviousRevision',
            'simultaneousPublicationSerializesRevisions'
        )
    }
    if ($number -eq 7 -or $number -ge 17) {
        $suite.failsafe['integration.PublicSnapshotCacheIT'] = @(
            'missStoreHitExpiryAndRepopulation',
            'corruptAndOversizedValuesFallBackToPostgres',
            'retirementAndRollbackRespectDatabasePointer',
            'unavailableCacheAndRecovery'
        )
    }
    if ($number -eq 8 -or $number -ge 17) {
        $suite.failsafe['integration.ContactIT'] = @(
            'submissionValidationAndQuotas',
            'managementAndManualRepliedStatus',
            'acceptanceCanPrecedeRollbackAndDuplicateOnRetry',
            'failedNotificationStillCommitsAndReplyFailurePreservesState',
            'noSubmissionMailBeforeCommitOrWhenDisabled'
        )
    }
    if ($number -eq 8 -or $number -ge 17) {
        $suite.surefire['service.EmailProviderUnitTest'] = @(
            'disabledOrInvalidNeverCallsTransport',
            'providerRequestAndAcceptance',
            'rejectsTimeoutMissingReceiptAndProviderFailure'
        )
    }
    if ($number -eq 9 -or $number -ge 17) {
        $suite.surefire['service.EmailTemplateContractUnitTest'] = @(
            'templateContract(EmailTemplateType)[1]',
            'templateContract(EmailTemplateType)[2]',
            'templateContract(EmailTemplateType)[3]',
            'templateContract(EmailTemplateType)[4]',
            'templateContract(EmailTemplateType)[5]',
            'templateContract(EmailTemplateType)[6]',
            'templateContract(EmailTemplateType)[7]',
            'templateContract(EmailTemplateType)[8]'
        )
    }
    if ($number -eq 10 -or $number -ge 17) {
        $suite.failsafe['integration.PasswordRecoveryIT'] = @(
            'genericResponsesAndNoDeliveryForIneligibleAccounts',
            'digestExpiryRevocationAndWindowCleanup',
            'byteBoundarySingleUseAndSessionInvalidation',
            'rollbackAndConcurrentSingleUse',
            'globalQuotaAndPostCommitDeliveryFailure',
            'lockoutAlertsButExistingSessionRemainsActive'
        )
    }
    if ($number -eq 11 -or $number -ge 17) {
        $suite.failsafe['integration.MediaApiIT'] = @(
            'uploadMetadataAndAuthenticatedDownloads',
            'publishedReferenceBecomesUnavailableAfterArchive',
            'missingAndDamagedFilesAreUnavailable',
            'purgeCanLoseObjectBeforeCommit',
            'rollbackCleansUploadsUnlessCompensationFails'
        )
    }
    if ($number -eq 12 -or $number -ge 17) {
        $suite.surefire['service.MediaDocumentUnitTest'] = @(
            'imagesAreDecodedAndCleaned',
            'rejectsInvalidNamesTypesSizesAndDimensions',
            'pdfPolicyRejectsFormsEncryptionAndOverLimitPages'
        )
    }
    if ($number -eq 13 -or $number -ge 17) {
        $suite.surefire['service.MediaStorageUnitTest'] = @(
            'localLifecycleAndConfinement',
            'concurrentWritesNeverOverwrite',
            'simulatedCloudContractAndSafeFailures'
        )
    }
    if ($number -eq 14 -or $number -ge 17) {
        $suite.failsafe['integration.ApiExceptionHandlingIT'] = @(
            'missingMalformedBlankAndWrongMediaType',
            'routeParametersConflictsAndConstraints',
            'controlledServerAndSizeFailuresAreRedacted'
        )
    }
    if ($number -eq 15 -or $number -ge 17) {
        $suite.failsafe['integration.SecurityBoundaryIT'] = @(
            'publicAndProtectedRouteMatrix',
            'statelessHeadersAndCors',
            'denyUnlistedEndpointsAndInspectProductionDefaults',
            'credentialDtoAndNotificationLogsAreRedacted'
        )
    }
    if ($number -eq 16 -or $number -ge 17) {
        $suite.failsafe['integration.BackendConcurrencyIT'] = @(
            'concurrentAdminContentAndMediaEdits',
            'duplicateAndPublishingRaces',
            'simultaneousRefreshAndRecoveryConsumption',
            'boundedReadAndWriteTimings',
            'fallbackTransactionAndProviderTimings'
        )
    }
    if ($number -eq 17 -or $number -ge 17) {
        $suite.failsafe['integration.PortfolioJourneyIT'] = @(
            'loginRefreshAndLogout',
            'inviteRecoverAndSignIn',
            'cachedSnapshotEditAndRetirement',
            'visitorMessageAndAdminReply',
            'imageAssociationAndRestriction',
            'currentResumeDownloadAndReplacement',
            'resetInvalidatesAllActiveSessions'
        )
    }
}
$build = Join-Path $root "target/approved-$Phase"
$compiled = Join-Path $build 'test-classes'
$wrapper = if ($env:OS -eq 'Windows_NT') { Join-Path $root 'mvnw.cmd' } else { Join-Path $root 'mvnw' }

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
    if ($number -ge 4) {
        $allowed += @('support.BackendFixture', 'support.RedisTestEnvironment')
    }
    $descriptor = Join-Path $compiled 'META-INF/services/org.testcontainers.core.CreateContainerCmdModifier'
    $provider = $package + '.support.IsolatedTestEnvironment$LoopbackPorts'
    if ((Get-Content -LiteralPath $descriptor -Raw).Trim() -cne $provider -or
        !(Test-Path -LiteralPath (Join-Path $compiled ($provider.Replace('.', '/') + '.class')))) {
        throw 'Missing loopback-only Testcontainers provider'
    }
    $classes = Get-ChildItem -LiteralPath $compiled -Filter '*.class' -Recurse | ForEach-Object {
        $_.FullName.Substring($compiled.Length + 1) -replace '\.class$', '' -replace '[\\/]', '.'
    }
    $topLevelClasses = $classes | ForEach-Object { ($_ -split '\$', 2)[0] } | Sort-Object -Unique
    Assert-ExactMembership $topLevelClasses @($allowed | ForEach-Object { "$package.$_" }) 'Compiled classes'
    Write-Host 'Verified the approved compiled class allowlist before test execution.'

    if ($number -ge 4 -and $number -lt 18) {
        $goals = @('surefire:test')
        if ($suite.failsafe.Count) { $goals += @('failsafe:integration-test', 'failsafe:verify') }
        & $wrapper $profiles @goals
        $mavenExit = $LASTEXITCODE
    } elseif ($Phase -eq '11.21.3') {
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
    if ($number -eq 18 -and $mavenExit -eq 0) {
        foreach ($artifact in 'portfolio-backend.war', 'jacoco.exec', 'jacoco/jacoco.xml', 'jacoco/index.html') {
            if ((Get-Item -LiteralPath (Join-Path $build $artifact)).Length -le 0) { throw "Missing $artifact" }
        }
    }
    exit $mavenExit
} finally {
    Remove-Item Env:MAVEN_SKIP_RC
    Pop-Location
}

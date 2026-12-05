package com.souvik.portfolio_backend.exception;

import com.souvik.portfolio_backend.dto.ApiErrorResponse;
import com.souvik.portfolio_backend.dto.FieldViolation;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** MVC/domain errors only. Security filter errors will be handled in the JWT phase. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiErrorResponse> handleApiException(ApiException exception) {
        return response(exception.getErrorCode());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiErrorResponse> handleConcurrentUpdate(OptimisticLockingFailureException exception) {
        return response(ErrorCode.CONCURRENT_UPDATE);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataConflict(DataIntegrityViolationException exception) {
        // Do not echo SQL, database constraint names or input values.
        return response(ErrorCode.DATA_CONFLICT);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldViolation> violations = new ArrayList<>();
        String code = "HTTP_" + status.value();
        String message = status.is5xxServerError()
                ? "An unexpected server error occurred." : "The request could not be processed.";
        if (exception instanceof MethodArgumentNotValidException invalid) {
            code = ErrorCode.VALIDATION_FAILED.name();
            message = ErrorCode.VALIDATION_FAILED.message();
            invalid.getBindingResult().getFieldErrors().forEach(error ->
                    violations.add(new FieldViolation(error.getField(), "Invalid value.")));
            invalid.getBindingResult().getGlobalErrors().forEach(error ->
                    violations.add(new FieldViolation("request", "Invalid request.")));
        }
        ApiErrorResponse safeBody = ApiErrorResponse.of(status.value(), code, message,
                violations.stream().distinct().toList());
        return super.handleExceptionInternal(exception, safeBody, headers, status, request);
    }

    private ResponseEntity<ApiErrorResponse> response(ErrorCode code) {
        return ResponseEntity.status(code.status()).body(ApiErrorResponse.of(
                code.status().value(), code.name(), code.message(), List.of()));
    }
}

package com.idp.framework.web;

import com.idp.framework.core.api.ApiResponse;
import com.idp.framework.core.api.ErrorCode;
import com.idp.framework.core.api.ErrorDetail;
import com.idp.framework.core.error.IdpException;
import com.idp.framework.core.logging.IdpLoggingConstants;
import com.idp.framework.web.filter.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.core.Ordered.HIGHEST_PRECEDENCE;

/**
 * Global exception handler returning consistent {@link ApiResponse} error envelopes.
 */
@RestControllerAdvice
@Order(HIGHEST_PRECEDENCE)
@ConditionalOnProperty(prefix = "idp.web.error-handling", name = "enabled", havingValue = "true", matchIfMissing = true)
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Invalid value",
                        (existing, replacement) -> existing,
                        LinkedHashMap::new));

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("fieldErrors", fieldErrors);

        ErrorDetail error = ErrorDetail.of(ErrorCode.VALIDATION_ERROR, "Request validation failed.", details);
        return toResponse(HttpStatus.BAD_REQUEST, error, ex, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        Map<String, String> violations = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        v -> v.getPropertyPath() != null ? v.getPropertyPath().toString() : "",
                        ConstraintViolation::getMessage,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new));

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("violations", violations);

        ErrorDetail error = ErrorDetail.of(ErrorCode.CONSTRAINT_VIOLATION, "Constraint violation.", details);
        return toResponse(HttpStatus.BAD_REQUEST, error, ex, request);
    }

    @ExceptionHandler(IdpException.class)
    public ResponseEntity<ApiResponse<Void>> handleIdpException(IdpException ex, HttpServletRequest request) {
        ErrorDetail error = ex.getError();
        if (error == null) {
            error = ErrorDetail.of(ErrorCode.UNEXPECTED_ERROR,
                    "An unexpected error occurred. Please contact support if this persists.");
        }
        HttpStatus status = resolveStatus(ex);
        return toResponse(status, error, ex, request);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoHandler(NoHandlerFoundException ex, HttpServletRequest request) {
        ErrorDetail error = ErrorDetail.of(ErrorCode.NOT_FOUND, "Route not found.");
        return toResponse(HttpStatus.NOT_FOUND, error, ex, request);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleResponseStatus(ResponseStatusException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;
        ErrorDetail error = ErrorDetail.of(resolveErrorCode(status),
                ex.getReason() != null ? ex.getReason() : status.getReasonPhrase());
        return toResponse(status, error, ex, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleAny(Exception ex, HttpServletRequest request) {
        ErrorDetail error = ErrorDetail.of(ErrorCode.UNEXPECTED_ERROR,
                "An unexpected error occurred. Please contact support if this persists.");
        return toResponse(HttpStatus.INTERNAL_SERVER_ERROR, error, ex, request);
    }

    private ResponseEntity<ApiResponse<Void>> toResponse(HttpStatus status, ErrorDetail error,
                                                          Exception ex, HttpServletRequest request) {
        String correlationId = resolveCorrelationId(request);

        if (status.is5xxServerError()) {
            log.error("Unhandled exception status={} code={} correlationId={}",
                    status.value(), error.getCode(), correlationId, ex);
        } else {
            log.warn("Handled exception status={} code={} correlationId={}",
                    status.value(), error.getCode(), correlationId);
        }

        ApiResponse<Void> body = ApiResponse.error(error, correlationId);
        return ResponseEntity.status(status)
                .header(CorrelationIdFilter.HEADER, correlationId)
                .body(body);
    }

    private String resolveCorrelationId(HttpServletRequest request) {
        String fromMdc = MDC.get(IdpLoggingConstants.MDC_CORRELATION_ID);
        if (fromMdc != null && !fromMdc.isBlank()) return fromMdc;
        if (request != null) {
            String fromHeader = request.getHeader(CorrelationIdFilter.HEADER);
            if (fromHeader != null && !fromHeader.isBlank()) return fromHeader;
        }
        return UUID.randomUUID().toString();
    }

    private static HttpStatus resolveStatus(IdpException ex) {
        if (ex.getHttpStatus() != null) {
            try { return HttpStatus.valueOf(ex.getHttpStatus()); } catch (Exception ignored) {}
        }
        String code = ex.getError() != null ? ex.getError().getCode() : null;
        if (code == null) return HttpStatus.INTERNAL_SERVER_ERROR;
        if (ErrorCode.VALIDATION_ERROR.getCode().equals(code) || ErrorCode.BAD_REQUEST.getCode().equals(code))
            return HttpStatus.BAD_REQUEST;
        if (ErrorCode.UNAUTHORIZED.getCode().equals(code)) return HttpStatus.UNAUTHORIZED;
        if (ErrorCode.FORBIDDEN.getCode().equals(code)) return HttpStatus.FORBIDDEN;
        if (ErrorCode.NOT_FOUND.getCode().equals(code)) return HttpStatus.NOT_FOUND;
        if (ErrorCode.CONFLICT.getCode().equals(code)) return HttpStatus.CONFLICT;
        if (ErrorCode.TOO_MANY_REQUESTS.getCode().equals(code)) return HttpStatus.TOO_MANY_REQUESTS;
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private static ErrorCode resolveErrorCode(HttpStatus status) {
        return switch (status) {
            case BAD_REQUEST -> ErrorCode.BAD_REQUEST;
            case UNAUTHORIZED -> ErrorCode.UNAUTHORIZED;
            case FORBIDDEN -> ErrorCode.FORBIDDEN;
            case NOT_FOUND -> ErrorCode.NOT_FOUND;
            case CONFLICT -> ErrorCode.CONFLICT;
            case TOO_MANY_REQUESTS -> ErrorCode.TOO_MANY_REQUESTS;
            default -> ErrorCode.UNEXPECTED_ERROR;
        };
    }
}

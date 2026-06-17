package com.doctoravailability.exception;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidationException(MethodArgumentNotValidException exception,
			HttpServletRequest request) {
		Map<String, String> fieldErrors = new LinkedHashMap<>();
		for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
			fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
		}
		for (ObjectError objectError : exception.getBindingResult().getGlobalErrors()) {
			fieldErrors.put(objectError.getObjectName(), objectError.getDefaultMessage());
		}

		ApiErrorResponse errorResponse = new ApiErrorResponse(now(), HttpStatus.BAD_REQUEST.value(),
				HttpStatus.BAD_REQUEST.getReasonPhrase(), "Validation failed", requestPath(request), fieldErrors);
		return ResponseEntity.badRequest().body(errorResponse);
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ApiErrorResponse> handleResponseStatusException(ResponseStatusException exception,
			HttpServletRequest request) {
		HttpStatusCode statusCode = exception.getStatusCode();
		String error = resolveReasonPhrase(statusCode);
		String message = exception.getReason() != null ? exception.getReason() : error;
		ApiErrorResponse body = new ApiErrorResponse(now(), statusCode.value(), error, message,
				requestPath(request), null);
		return ResponseEntity.status(statusCode.value()).body(body);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException exception,
			HttpServletRequest request) {
		ApiErrorResponse body = new ApiErrorResponse(now(), HttpStatus.FORBIDDEN.value(),
				HttpStatus.FORBIDDEN.getReasonPhrase(), "Access denied", requestPath(request), null);
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ApiErrorResponse> handleAuthentication(AuthenticationException exception,
			HttpServletRequest request) {
		ApiErrorResponse body = new ApiErrorResponse(now(), HttpStatus.UNAUTHORIZED.value(),
				HttpStatus.UNAUTHORIZED.getReasonPhrase(), "Unauthorized", requestPath(request), null);
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
	}

	@ExceptionHandler({ NoHandlerFoundException.class, NoResourceFoundException.class })
	public ResponseEntity<ApiErrorResponse> handleNotFound(Exception exception, HttpServletRequest request) {
		ApiErrorResponse body = new ApiErrorResponse(now(), HttpStatus.NOT_FOUND.value(),
				HttpStatus.NOT_FOUND.getReasonPhrase(), "Endpoint not found", requestPath(request), null);
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleBadJson(HttpMessageNotReadableException exception,
			HttpServletRequest request) {
		ApiErrorResponse body = new ApiErrorResponse(now(), HttpStatus.BAD_REQUEST.value(),
				HttpStatus.BAD_REQUEST.getReasonPhrase(), "Malformed JSON request", requestPath(request), null);
		return ResponseEntity.badRequest().body(body);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException exception,
			HttpServletRequest request) {
		String message = "Invalid value for parameter: " + exception.getName();
		ApiErrorResponse body = new ApiErrorResponse(now(), HttpStatus.BAD_REQUEST.value(),
				HttpStatus.BAD_REQUEST.getReasonPhrase(), message, requestPath(request), null);
		return ResponseEntity.badRequest().body(body);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException exception,
			HttpServletRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		exception.getConstraintViolations()
				.forEach(violation -> errors.put(String.valueOf(violation.getPropertyPath()), violation.getMessage()));
		ApiErrorResponse body = new ApiErrorResponse(now(), HttpStatus.BAD_REQUEST.value(),
				HttpStatus.BAD_REQUEST.getReasonPhrase(), "Validation failed", requestPath(request), errors);
		return ResponseEntity.badRequest().body(body);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleUnhandled(Exception exception, HttpServletRequest request) {
		log.error("Unhandled exception for path {}", requestPath(request), exception);
		ApiErrorResponse body = new ApiErrorResponse(now(), HttpStatus.INTERNAL_SERVER_ERROR.value(),
				HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), "Internal server error", requestPath(request), null);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
	}

	private static String now() {
		return OffsetDateTime.now().toString();
	}

	private static String requestPath(HttpServletRequest request) {
		return request != null ? request.getRequestURI() : null;
	}

	private static String resolveReasonPhrase(HttpStatusCode statusCode) {
		if (statusCode == null) {
			return "Unknown";
		}
		HttpStatus resolved = HttpStatus.resolve(statusCode.value());
		return resolved != null ? resolved.getReasonPhrase() : "HTTP " + statusCode.value();
	}
}

package com.doctoravailability.exception;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiErrorResponse(
		String timestamp,
		int status,
		String error,
		String message,
		String path,
		Map<String, String> errors
) {
}

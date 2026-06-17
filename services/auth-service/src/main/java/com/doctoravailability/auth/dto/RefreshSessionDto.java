package com.doctoravailability.auth.dto;

import java.time.LocalDateTime;

public record RefreshSessionDto(
	Long id,
	LocalDateTime createdAt,
	LocalDateTime lastUsedAt,
	LocalDateTime expiresAt,
	String ipAddress,
	String userAgent,
	boolean currentSession
) {
}

package com.doctoravailability.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefreshSessionDto {

	private Long sessionId;
	private LocalDateTime createdAt;
	private LocalDateTime lastUsedAt;
	private LocalDateTime expiresAt;
	private String ipAddress;
	private String userAgent;
	private boolean currentSession;
}

package com.doctoravailability.auth.service;

import java.util.List;

import com.doctoravailability.auth.dto.AuthClientMetaDto;
import com.doctoravailability.auth.dto.AuthLoginRequest;
import com.doctoravailability.auth.dto.AuthRegisterRequest;
import com.doctoravailability.auth.dto.AuthSessionDto;
import com.doctoravailability.auth.dto.RefreshSessionDto;

public interface AuthService {

	AuthSessionDto register(AuthRegisterRequest registerRequest, AuthClientMetaDto clientMeta);

	AuthSessionDto login(AuthLoginRequest loginRequest, AuthClientMetaDto clientMeta);

	AuthSessionDto refresh(String refreshToken, AuthClientMetaDto clientMeta);

	void logout(String refreshToken);

	void logoutAll(String username);

	List<RefreshSessionDto> getActiveSessions(String username, String currentRefreshToken);

	void revokeSession(String username, Long sessionId);
}

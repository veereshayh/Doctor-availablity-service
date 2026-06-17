package com.doctoravailability.service;

import com.doctoravailability.dto.AuthLoginRequest;
import com.doctoravailability.dto.AuthClientMetaDto;
import com.doctoravailability.dto.AuthRegisterRequest;
import com.doctoravailability.dto.AuthSessionDto;
import com.doctoravailability.dto.RefreshSessionDto;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public interface AuthService {

	AuthSessionDto register(AuthRegisterRequest registerRequest, MultipartFile doctorCertificate, AuthClientMetaDto clientMeta);

	AuthSessionDto login(AuthLoginRequest loginRequest, AuthClientMetaDto clientMeta);

	AuthSessionDto refresh(String refreshToken, AuthClientMetaDto clientMeta);

	void logout(String refreshToken);

	void logoutAll(String username);

	List<RefreshSessionDto> getActiveSessions(String username, String currentRefreshToken);

	void revokeSession(String username, Long sessionId);
}

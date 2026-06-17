package com.doctoravailability.Controller;

import java.util.Map;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.multipart.MultipartFile;

import com.doctoravailability.dto.AuthClientMetaDto;
import com.doctoravailability.dto.AuthLoginRequest;
import com.doctoravailability.dto.AuthRegisterRequest;
import com.doctoravailability.dto.AuthResponse;
import com.doctoravailability.dto.RefreshSessionDto;
import com.doctoravailability.dto.AuthSessionDto;
import com.doctoravailability.security.AuthCookieService;
import com.doctoravailability.service.AuthService;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private AuthService authService;

	@Autowired
	private AuthCookieService authCookieService;

	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @ModelAttribute AuthRegisterRequest registerRequest,
			@RequestPart(value = "doctorCertificate", required = false) MultipartFile doctorCertificate,
			HttpServletRequest request, HttpServletResponse response) {
		AuthSessionDto authSession = authService.register(registerRequest, doctorCertificate, extractClientMeta(request));
		authCookieService.addAuthCookie(response, authSession.getAccessToken());
		authCookieService.addRefreshCookie(response, authSession.getRefreshToken());
		return ResponseEntity.ok(authSession.toAuthResponse());
	}

	/**
	 * CSRF bootstrap endpoint.
	 *
	 * With cookie-based auth, clients should call this once and then include the
	 * token in the {@code X-XSRF-TOKEN} header for all POST/PUT/DELETE requests.
	 */
	@GetMapping("/csrf")
	public ResponseEntity<Map<String, String>> csrf(CsrfToken csrfToken) {
		return ResponseEntity.ok(Map.of("token", csrfToken != null ? csrfToken.getToken() : ""));
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthLoginRequest loginRequest,
			HttpServletRequest request, HttpServletResponse response) {
		AuthSessionDto authSession = authService.login(loginRequest, extractClientMeta(request));
		authCookieService.addAuthCookie(response, authSession.getAccessToken());
		authCookieService.addRefreshCookie(response, authSession.getRefreshToken());
		return ResponseEntity.ok(authSession.toAuthResponse());
	}

	@PostMapping("/refresh")
	public ResponseEntity<AuthResponse> refresh(HttpServletRequest request, HttpServletResponse response) {
		String refreshToken = authCookieService.extractRefreshTokenFromCookies(request);
		AuthSessionDto authSession = authService.refresh(refreshToken, extractClientMeta(request));
		authCookieService.addAuthCookie(response, authSession.getAccessToken());
		authCookieService.addRefreshCookie(response, authSession.getRefreshToken());
		return ResponseEntity.ok(authSession.toAuthResponse());
	}

	@PostMapping("/logout")
	public ResponseEntity<Map<String, String>> logout(HttpServletRequest request, HttpServletResponse response) {
		String refreshToken = authCookieService.extractRefreshTokenFromCookies(request);
		authService.logout(refreshToken);
		authCookieService.clearAuthCookie(response);
		authCookieService.clearRefreshCookie(response);
		return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
	}

	@PreAuthorize("isAuthenticated()")
	@GetMapping("/sessions")
	public ResponseEntity<List<RefreshSessionDto>> getSessions(HttpServletRequest request, Authentication authentication) {
		String currentRefreshToken = authCookieService.extractRefreshTokenFromCookies(request);
		return ResponseEntity.ok(authService.getActiveSessions(authentication.getName(), currentRefreshToken));
	}

	@PreAuthorize("isAuthenticated()")
	@DeleteMapping("/sessions/{sessionId}")
	public ResponseEntity<Map<String, String>> revokeSession(@PathVariable Long sessionId, Authentication authentication) {
		authService.revokeSession(authentication.getName(), sessionId);
		return ResponseEntity.ok(Map.of("message", "Session revoked successfully"));
	}

	@PreAuthorize("isAuthenticated()")
	@PostMapping("/logout-all")
	public ResponseEntity<Map<String, String>> logoutAll(HttpServletResponse response, Authentication authentication) {
		authService.logoutAll(authentication.getName());
		authCookieService.clearAuthCookie(response);
		authCookieService.clearRefreshCookie(response);
		return ResponseEntity.ok(Map.of("message", "Logged out from all sessions"));
	}

	private AuthClientMetaDto extractClientMeta(HttpServletRequest request) {
		String forwardedFor = request.getHeader("X-Forwarded-For");
		String ipAddress = (forwardedFor != null && !forwardedFor.isBlank()) ? forwardedFor.split(",")[0].trim()
				: request.getRemoteAddr();
		String userAgent = request.getHeader("User-Agent");
		return new AuthClientMetaDto(ipAddress, userAgent);
	}
}

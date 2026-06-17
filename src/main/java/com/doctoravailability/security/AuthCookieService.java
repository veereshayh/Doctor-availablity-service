package com.doctoravailability.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class AuthCookieService {

	@Value("${app.auth.cookie-name:AUTH_TOKEN}")
	private String authCookieName;

	@Value("${app.auth.refresh-cookie-name:REFRESH_TOKEN}")
	private String refreshCookieName;

	@Value("${app.auth.cookie-secure:false}")
	private boolean cookieSecure;

	@Value("${app.auth.cookie-same-site:Lax}")
	private String cookieSameSite;

	@Value("${app.auth.cookie-domain:}")
	private String cookieDomain;

	@Value("${app.jwt.expiration-ms}")
	private long jwtExpirationMs;

	@Value("${app.jwt.refresh-expiration-ms}")
	private long refreshJwtExpirationMs;

	public void addAuthCookie(HttpServletResponse response, String token) {
		ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(authCookieName, token).httpOnly(true)
				.secure(cookieSecure).path("/").sameSite(cookieSameSite).maxAge(jwtExpirationMs / 1000);
		if (cookieDomain != null && !cookieDomain.isBlank()) {
			builder.domain(cookieDomain.trim());
		}
		ResponseCookie cookie = builder.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	public void clearAuthCookie(HttpServletResponse response) {
		ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(authCookieName, "").httpOnly(true)
				.secure(cookieSecure).path("/").sameSite(cookieSameSite).maxAge(0);
		if (cookieDomain != null && !cookieDomain.isBlank()) {
			builder.domain(cookieDomain.trim());
		}
		ResponseCookie cookie = builder.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	public void addRefreshCookie(HttpServletResponse response, String token) {
		ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(refreshCookieName, token).httpOnly(true)
				.secure(cookieSecure).path("/").sameSite(cookieSameSite).maxAge(refreshJwtExpirationMs / 1000);
		if (cookieDomain != null && !cookieDomain.isBlank()) {
			builder.domain(cookieDomain.trim());
		}
		ResponseCookie cookie = builder.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	public void clearRefreshCookie(HttpServletResponse response) {
		ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(refreshCookieName, "").httpOnly(true)
				.secure(cookieSecure).path("/").sameSite(cookieSameSite).maxAge(0);
		if (cookieDomain != null && !cookieDomain.isBlank()) {
			builder.domain(cookieDomain.trim());
		}
		ResponseCookie cookie = builder.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	public String extractTokenFromCookies(HttpServletRequest request) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return null;
		}
		for (Cookie cookie : cookies) {
			if (authCookieName.equals(cookie.getName())) {
				return cookie.getValue();
			}
		}
		return null;
	}

	public String extractRefreshTokenFromCookies(HttpServletRequest request) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return null;
		}
		for (Cookie cookie : cookies) {
			if (refreshCookieName.equals(cookie.getName())) {
				return cookie.getValue();
			}
		}
		return null;
	}
}

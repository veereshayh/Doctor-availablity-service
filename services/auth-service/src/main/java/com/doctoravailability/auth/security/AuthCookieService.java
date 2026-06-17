package com.doctoravailability.auth.security;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class AuthCookieService {

	private static final String AUTH_COOKIE = "DHUB_ACCESS";
	private static final String REFRESH_COOKIE = "DHUB_REFRESH";

	@Value("${app.cookies.secure:false}")
	private boolean secureCookies;

	@Value("${app.cookies.same-site:Lax}")
	private String sameSite;

	@Value("${app.cookies.domain:}")
	private String cookieDomain;

	@Value("${app.jwt.expiration-ms}")
	private long accessExpirationMs;

	@Value("${app.jwt.refresh-expiration-ms}")
	private long refreshExpirationMs;

	public void addAuthCookie(HttpServletResponse response, String token) {
		addCookie(response, AUTH_COOKIE, token, accessExpirationMs);
	}

	public void addRefreshCookie(HttpServletResponse response, String token) {
		addCookie(response, REFRESH_COOKIE, token, refreshExpirationMs);
	}

	public void clearAuthCookie(HttpServletResponse response) {
		clearCookie(response, AUTH_COOKIE);
	}

	public void clearRefreshCookie(HttpServletResponse response) {
		clearCookie(response, REFRESH_COOKIE);
	}

	public String extractAccessTokenFromCookies(HttpServletRequest request) {
		return extractCookie(request, AUTH_COOKIE).orElse(null);
	}

	public String extractRefreshTokenFromCookies(HttpServletRequest request) {
		return extractCookie(request, REFRESH_COOKIE).orElse(null);
	}

	private void addCookie(HttpServletResponse response, String name, String value, long maxAgeMs) {
		ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, value).httpOnly(true)
				.secure(secureCookies).sameSite(sameSite).path("/").maxAge(Duration.ofMillis(maxAgeMs));
		if (cookieDomain != null && !cookieDomain.isBlank()) {
			builder.domain(cookieDomain);
		}
		ResponseCookie cookie = builder.build();
		response.addHeader("Set-Cookie", cookie.toString());
	}

	private void clearCookie(HttpServletResponse response, String name) {
		ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, "").httpOnly(true)
				.secure(secureCookies).sameSite(sameSite).path("/").maxAge(Duration.ZERO);
		if (cookieDomain != null && !cookieDomain.isBlank()) {
			builder.domain(cookieDomain);
		}
		ResponseCookie cookie = builder.build();
		response.addHeader("Set-Cookie", cookie.toString());
	}

	private Optional<String> extractCookie(HttpServletRequest request, String name) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return Optional.empty();
		}
		return Arrays.stream(cookies).filter(cookie -> name.equals(cookie.getName())).map(Cookie::getValue).findFirst();
	}
}

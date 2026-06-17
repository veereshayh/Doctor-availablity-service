package com.doctoravailability.gateway;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class GatewayJwtService {

	@Value("${app.jwt.secret}")
	private String jwtSecret;

	public GatewayJwtPrincipal parseAccessToken(String token) {
		Claims claims = parseClaims(token);
		Object tokenType = claims.get("tokenType");
		if (tokenType != null && !"access".equalsIgnoreCase(tokenType.toString())) {
			throw new JwtException("Token is not an access token");
		}
		String username = claims.getSubject();
		Object roleClaim = claims.get("role");
		String role = roleClaim != null ? roleClaim.toString() : "";
		if (username == null || username.isBlank() || role.isBlank()) {
			throw new JwtException("Token is missing required subject or role");
		}
		return new GatewayJwtPrincipal(username, role.toUpperCase());
	}

	private Claims parseClaims(String token) {
		return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
	}

	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}
}

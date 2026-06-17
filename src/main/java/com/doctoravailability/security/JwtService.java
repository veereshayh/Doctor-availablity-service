package com.doctoravailability.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	@Value("${app.jwt.secret}")
	private String jwtSecret;

	@Value("${app.jwt.expiration-ms}")
	private long jwtExpirationMs;

	@Value("${app.jwt.refresh-expiration-ms}")
	private long refreshJwtExpirationMs;

	public String generateAccessToken(String username, String role) {
		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

		return Jwts.builder().id(UUID.randomUUID().toString()).subject(username).claim("role", role)
				.claim("tokenType", "access").issuedAt(now)
				.expiration(expiryDate).signWith(getSigningKey()).compact();
	}

	public String generateRefreshToken(String username) {
		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + refreshJwtExpirationMs);

		return Jwts.builder().id(UUID.randomUUID().toString()).subject(username).claim("tokenType", "refresh")
				.issuedAt(now).expiration(expiryDate)
				.signWith(getSigningKey()).compact();
	}

	public String extractUsername(String token) {
		return extractAllClaims(token).getSubject();
	}

	public boolean isTokenValid(String token, UserDetails userDetails) {
		String username = extractUsername(token);
		return username.equals(userDetails.getUsername()) && !extractAllClaims(token).getExpiration().before(new Date());
	}

	public boolean isAccessTokenValid(String token, UserDetails userDetails) {
		String tokenType = extractTokenType(token);
		return "access".equalsIgnoreCase(tokenType) && isTokenValid(token, userDetails);
	}

	public boolean isRefreshToken(String token) {
		return "refresh".equalsIgnoreCase(extractTokenType(token));
	}

	public boolean isTokenExpired(String token) {
		return extractAllClaims(token).getExpiration().before(new Date());
	}

	public Date extractExpiration(String token) {
		return extractAllClaims(token).getExpiration();
	}

	public String extractTokenType(String token) {
		Object tokenType = extractAllClaims(token).get("tokenType");
		return tokenType != null ? tokenType.toString() : "access";
	}

	public boolean isParsable(String token) {
		try {
			extractAllClaims(token);
			return true;
		} catch (JwtException | IllegalArgumentException exception) {
			return false;
		}
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
	}

	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}
}

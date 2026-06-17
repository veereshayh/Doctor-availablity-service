package com.doctoravailability.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	@Autowired
	private JwtService jwtService;

	@Autowired
	private CustomUserDetailsService customUserDetailsService;

	@Autowired
	private AuthCookieService authCookieService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		if (isPublicAuthEndpoint(request)) {
			filterChain.doFilter(request, response);
			return;
		}
		String jwt = extractToken(request);
		if (jwt == null || jwt.isBlank()) {
			filterChain.doFilter(request, response);
			return;
		}
		try {
			String username = jwtService.extractUsername(jwt);
			if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
				UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
				if (jwtService.isAccessTokenValid(jwt, userDetails)) {
					UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());
					authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					SecurityContextHolder.getContext().setAuthentication(authenticationToken);
				}
			}
		} catch (JwtException | IllegalArgumentException | AuthenticationException ignored) {
			// Ignore invalid tokens and continue without authentication.
		}

		filterChain.doFilter(request, response);
	}

	private String extractToken(HttpServletRequest request) {
		String authHeader = request.getHeader("Authorization");
		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			return authHeader.substring(7);
		}
		return authCookieService.extractTokenFromCookies(request);
	}

	private boolean isPublicAuthEndpoint(HttpServletRequest request) {
		String path = request.getRequestURI();
		String method = request.getMethod();
		if (path == null || method == null) {
			return false;
		}
		if ("GET".equalsIgnoreCase(method) && "/auth/csrf".equals(path)) {
			return true;
		}
		return "POST".equalsIgnoreCase(method)
				&& ("/auth/login".equals(path)
						|| "/auth/register".equals(path)
						|| "/auth/refresh".equals(path)
						|| "/auth/logout".equals(path));
	}
}

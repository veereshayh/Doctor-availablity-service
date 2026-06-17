package com.doctoravailability.common.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class GatewayHeaderAuthenticationFilter extends OncePerRequestFilter {

	public static final String USER_HEADER = "X-Authenticated-User";
	public static final String ROLE_HEADER = "X-Authenticated-Role";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String username = request.getHeader(USER_HEADER);
		String role = request.getHeader(ROLE_HEADER);
		if (username != null && !username.isBlank() && role != null && !role.isBlank()
				&& SecurityContextHolder.getContext().getAuthentication() == null) {
			String authority = role.startsWith("ROLE_") ? role : "ROLE_" + role;
			SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(username, null,
					List.of(new SimpleGrantedAuthority(authority))));
		}
		filterChain.doFilter(request, response);
	}
}

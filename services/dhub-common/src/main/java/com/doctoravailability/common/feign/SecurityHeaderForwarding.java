package com.doctoravailability.common.feign;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;

public final class SecurityHeaderForwarding {

	public static final String USER_HEADER = "X-Authenticated-User";
	public static final String ROLE_HEADER = "X-Authenticated-Role";

	private SecurityHeaderForwarding() {
	}

	public static void apply(RequestTemplate template) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()) {
			template.header(USER_HEADER, authentication.getName());
			authentication.getAuthorities().stream().findFirst()
					.map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
					.ifPresent(role -> template.header(ROLE_HEADER, role));
			return;
		}
		forwardCurrentRequestHeader(template, USER_HEADER);
		forwardCurrentRequestHeader(template, ROLE_HEADER);
	}

	private static void forwardCurrentRequestHeader(RequestTemplate template, String headerName) {
		RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
		if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
			return;
		}
		HttpServletRequest request = servletAttributes.getRequest();
		String value = request.getHeader(headerName);
		if (value != null && !value.isBlank()) {
			template.header(headerName, value);
		}
	}
}

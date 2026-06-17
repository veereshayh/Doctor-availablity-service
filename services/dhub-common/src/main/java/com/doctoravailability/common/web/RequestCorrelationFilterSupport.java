package com.doctoravailability.common.web;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public abstract class RequestCorrelationFilterSupport extends OncePerRequestFilter {

	private final boolean logCompletion;

	protected RequestCorrelationFilterSupport() {
		this(true);
	}

	protected RequestCorrelationFilterSupport(boolean logCompletion) {
		this.logCompletion = logCompletion;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String requestId = request.getHeader(RequestCorrelation.REQUEST_ID_HEADER);
		if (requestId == null || requestId.isBlank()) {
			requestId = UUID.randomUUID().toString();
		}
		request.setAttribute(RequestCorrelation.REQUEST_ID_ATTRIBUTE, requestId);
		RequestCorrelation.bind(requestId, request.getRequestURI(), request.getMethod());
		response.setHeader(RequestCorrelation.REQUEST_ID_HEADER, requestId);
		try {
			filterChain.doFilter(request, response);
			if (logCompletion) {
				LoggerFactory.getLogger(getClass()).info("Completed request with status={}", response.getStatus());
			}
		} finally {
			RequestCorrelation.clear();
		}
	}
}

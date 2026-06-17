package com.doctoravailability.admin;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.doctoravailability.common.feign.RequestIdForwarding;
import com.doctoravailability.common.feign.SecurityHeaderForwarding;
import com.doctoravailability.common.web.RequestCorrelation;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class FeignForwardingConfig {

	private static final List<String> FORWARDED_HEADERS = List.of("Authorization", "Cookie",
			RequestCorrelation.REQUEST_ID_HEADER);

	@Bean
	RequestInterceptor adminForwardingRequestInterceptor() {
		return template -> {
			forwardCurrentRequestHeaders(template);
			RequestIdForwarding.apply(template);
			SecurityHeaderForwarding.apply(template);
		};
	}

	private void forwardCurrentRequestHeaders(feign.RequestTemplate template) {
		RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
		if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
			return;
		}
		HttpServletRequest request = servletAttributes.getRequest();
		FORWARDED_HEADERS.forEach(header -> {
			String value = request.getHeader(header);
			if (value != null && !value.isBlank()) {
				template.header(header, value);
			}
		});
	}
}

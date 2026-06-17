package com.doctoravailability.availability;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.doctoravailability.common.feign.RequestIdForwarding;
import com.doctoravailability.common.feign.SecurityHeaderForwarding;

import feign.RequestInterceptor;

@Configuration
public class FeignRequestIdConfig {

	@Bean
	RequestInterceptor requestIdRequestInterceptor() {
		return template -> {
			RequestIdForwarding.apply(template);
			SecurityHeaderForwarding.apply(template);
		};
	}
}

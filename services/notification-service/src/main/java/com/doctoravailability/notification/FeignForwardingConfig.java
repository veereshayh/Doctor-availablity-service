package com.doctoravailability.notification;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.doctoravailability.common.feign.RequestIdForwarding;
import com.doctoravailability.common.feign.SecurityHeaderForwarding;

import feign.RequestInterceptor;

@Configuration
public class FeignForwardingConfig {

	@Bean
	RequestInterceptor requestForwardingInterceptor() {
		return template -> {
			RequestIdForwarding.apply(template);
			SecurityHeaderForwarding.apply(template);
		};
	}
}

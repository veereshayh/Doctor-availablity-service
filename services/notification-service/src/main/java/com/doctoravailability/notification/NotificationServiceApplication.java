package com.doctoravailability.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;

import com.doctoravailability.common.security.ServiceMethodSecurityConfig;
import com.doctoravailability.notification.config.NotificationDeliveryProperties;

@SpringBootApplication
@EnableFeignClients
@EnableConfigurationProperties(NotificationDeliveryProperties.class)
@Import(ServiceMethodSecurityConfig.class)
public class NotificationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationServiceApplication.class, args);
	}
}

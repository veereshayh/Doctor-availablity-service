package com.doctoravailability.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;

import com.doctoravailability.common.security.ServiceMethodSecurityConfig;

@SpringBootApplication
@EnableFeignClients
@Import(ServiceMethodSecurityConfig.class)
public class AdminServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AdminServiceApplication.class, args);
	}
}

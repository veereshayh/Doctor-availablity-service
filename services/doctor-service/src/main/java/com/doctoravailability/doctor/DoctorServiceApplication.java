package com.doctoravailability.doctor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Import;

import com.doctoravailability.common.security.ServiceMethodSecurityConfig;

@SpringBootApplication
@EnableCaching
@Import(ServiceMethodSecurityConfig.class)
public class DoctorServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(DoctorServiceApplication.class, args);
	}
}

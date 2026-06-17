package com.doctoravailability.patient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;

import com.doctoravailability.common.security.ServiceMethodSecurityConfig;

@SpringBootApplication
@EnableFeignClients
@Import(ServiceMethodSecurityConfig.class)
public class PatientServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PatientServiceApplication.class, args);
	}
}

package com.doctoravailability.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.doctoravailability.Controller.DoctorAvailabilityController;
import com.doctoravailability.exception.GlobalExceptionHandler;
import com.doctoravailability.service.DoctorAvailabilityService;

@ExtendWith(MockitoExtension.class)
class DoctorAvailabilityControllerValidationTest {

	private MockMvc mockMvc;

	@Mock
	private DoctorAvailabilityService doctorAvailabilityService;

	@InjectMocks
	private DoctorAvailabilityController doctorAvailabilityController;

	@BeforeEach
	void setUp() {
		LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();
		mockMvc = MockMvcBuilders.standaloneSetup(doctorAvailabilityController)
				.setControllerAdvice(new GlobalExceptionHandler())
				.setValidator(validator)
				.build();
	}

	@Test
	void shouldRejectAvailabilityPayloadWithPastDateAndMissingFields() throws Exception {
		String requestBody = """
				{
				  "availableDate": "2020-01-01",
				  "patientMessage": "Need to step out"
				}
				""";

		mockMvc.perform(post("/doctoravailability/").contentType(MediaType.APPLICATION_JSON).content(requestBody))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.errors.availableDate").exists())
				.andExpect(jsonPath("$.errors.startTime").exists())
				.andExpect(jsonPath("$.errors.endTime").exists());

		verifyNoInteractions(doctorAvailabilityService);
	}
}

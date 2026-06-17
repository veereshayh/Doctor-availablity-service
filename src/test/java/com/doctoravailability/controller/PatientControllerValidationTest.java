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

import com.doctoravailability.Controller.PatientController;
import com.doctoravailability.exception.GlobalExceptionHandler;
import com.doctoravailability.service.PatientService;

@ExtendWith(MockitoExtension.class)
class PatientControllerValidationTest {

	private MockMvc mockMvc;

	@Mock
	private PatientService patientService;

	@InjectMocks
	private PatientController patientController;

	@BeforeEach
	void setUp() {
		LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
		validator.afterPropertiesSet();
		mockMvc = MockMvcBuilders.standaloneSetup(patientController)
				.setControllerAdvice(new GlobalExceptionHandler())
				.setValidator(validator)
				.build();
	}

	@Test
	void shouldRejectInvalidPatientPayload() throws Exception {
		String requestBody = """
				{
				  "patientName": "",
				  "mobileNumber": "123",
				  "email": "not-an-email",
				  "city": "",
				  "preferredNotificationType": "",
				  "notificationEnabled": true
				}
				""";

		mockMvc.perform(post("/patient/").contentType(MediaType.APPLICATION_JSON).content(requestBody))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.errors.patientName").exists())
				.andExpect(jsonPath("$.errors.mobileNumber").exists())
				.andExpect(jsonPath("$.errors.email").exists())
				.andExpect(jsonPath("$.errors.city").exists())
				.andExpect(jsonPath("$.errors.preferredNotificationType").exists());

		verifyNoInteractions(patientService);
	}
}

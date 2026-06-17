package com.doctoravailability.doctor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.doctoravailability.doctor.dto.DoctorRequestDto;
import com.doctoravailability.doctor.dto.DoctorResponseDto;
import com.doctoravailability.doctor.dto.HospitalRequestDto;
import com.doctoravailability.doctor.dto.HospitalResponseDto;
import com.doctoravailability.doctor.repo.DoctorRepository;
import com.doctoravailability.doctor.repo.HospitalRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
		"spring.cloud.config.enabled=false",
		"eureka.client.enabled=false",
		"spring.datasource.url=jdbc:h2:mem:doctor_service_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.flyway.enabled=false"
})
@AutoConfigureMockMvc
class DoctorServiceIntegrationTest {

	private static final String AUTH_USER_HEADER = "X-Authenticated-User";
	private static final String AUTH_ROLE_HEADER = "X-Authenticated-Role";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private HospitalRepository hospitalRepository;

	@BeforeEach
	void cleanDatabase() {
		doctorRepository.deleteAll();
		hospitalRepository.deleteAll();
	}

	@Test
	void createsHospitalAndDoctorThenFindsDoctorBySearchFields() throws Exception {
		HospitalResponseDto hospital = createHospital("Apollo Central Hospital", "MG Road, Secunderabad", "Hyderabad");

		DoctorRequestDto doctorRequest = new DoctorRequestDto();
		doctorRequest.setDoctorName("Rajeev");
		doctorRequest.setSpecilazation("dental");
		doctorRequest.setHospitalId(hospital.id());

		MvcResult createDoctorResult = mockMvc.perform(post("/doctor/")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(doctorRequest)))
				.andExpect(status().isOk())
				.andReturn();
		DoctorResponseDto createdDoctor = objectMapper.readValue(
				createDoctorResult.getResponse().getContentAsString(), DoctorResponseDto.class);

		assertThat(createdDoctor.hospitalName()).isEqualTo("Apollo Central Hospital");
		assertThat(createdDoctor.city()).isEqualTo("Hyderabad");
		assertThat(createdDoctor.verificationStatus()).isEqualTo("PENDING");

		MvcResult searchResult = mockMvc.perform(get("/doctor/search-by-name")
						.param("doctorName", "Raj"))
				.andExpect(status().isOk())
				.andReturn();
		DoctorResponseDto[] doctors = objectMapper.readValue(
				searchResult.getResponse().getContentAsString(), DoctorResponseDto[].class);

		assertThat(doctors).extracting(DoctorResponseDto::doctorName).containsExactly("Rajeev");
	}

	@Test
	void rejectsDoctorWhenHospitalReferenceIsMissing() throws Exception {
		DoctorRequestDto doctorRequest = new DoctorRequestDto();
		doctorRequest.setDoctorName("Rajeev");
		doctorRequest.setSpecilazation("dental");

		mockMvc.perform(post("/doctor/")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(doctorRequest)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void searchesHospitalsByNameForDropdowns() throws Exception {
		createHospital("Apollo Central Hospital", "MG Road, Secunderabad", "Hyderabad");
		createHospital("Care City Hospital", "Main Road, Jayanagar", "Bangalore");

		MvcResult result = mockMvc.perform(get("/hospital/search-by-name")
						.param("hospitalName", "apollo"))
				.andExpect(status().isOk())
				.andReturn();
		HospitalResponseDto[] hospitals = objectMapper.readValue(
				result.getResponse().getContentAsString(), HospitalResponseDto[].class);

		assertThat(hospitals).extracting(HospitalResponseDto::hospitalName).containsExactly("Apollo Central Hospital");
	}

	private HospitalResponseDto createHospital(String name, String address, String city) throws Exception {
		HospitalRequestDto request = new HospitalRequestDto();
		request.setHospitalName(name);
		request.setAddress(address);
		request.setCity(city);

		MvcResult result = mockMvc.perform(post("/hospital/")
						.header(AUTH_USER_HEADER, "admin")
						.header(AUTH_ROLE_HEADER, "ADMIN")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andReturn();

		return objectMapper.readValue(result.getResponse().getContentAsString(), HospitalResponseDto.class);
	}
}

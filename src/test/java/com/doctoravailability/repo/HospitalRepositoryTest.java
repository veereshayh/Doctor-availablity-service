package com.doctoravailability.repo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.doctoravailability.model.Hospital;

@SpringBootTest
@ActiveProfiles("test")
class HospitalRepositoryTest {

	@Autowired
	private HospitalRepository hospitalRepository;

	@BeforeEach
	void setUp() {
		hospitalRepository.deleteAllInBatch();
	}

	@Test
	void shouldFindHospitalsByHospitalNameIgnoringCase() {
		Hospital apolloMain = buildHospital("Apollo Main", "Road 1", "Bengaluru");
		Hospital apolloClinic = buildHospital("Apollo Clinic", "Road 2", "Bengaluru");
		Hospital metro = buildHospital("Metro", "Road 3", "Mysuru");

		hospitalRepository.saveAll(List.of(apolloMain, apolloClinic, metro));

		List<Hospital> hospitals = hospitalRepository.findByHospitalNameContainingIgnoreCaseOrderByHospitalNameAsc("apollo");

		assertThat(hospitals).extracting(Hospital::getHospitalName).containsExactly("Apollo Clinic", "Apollo Main");
	}

	private Hospital buildHospital(String hospitalName, String address, String city) {
		Hospital hospital = new Hospital();
		hospital.setHospitalName(hospitalName);
		hospital.setAddress(address);
		hospital.setCity(city);
		return hospital;
	}
}

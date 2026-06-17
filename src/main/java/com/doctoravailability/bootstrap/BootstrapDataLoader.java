package com.doctoravailability.bootstrap;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.doctoravailability.model.AuthUser;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.model.Hospital;
import com.doctoravailability.model.Patient;
import com.doctoravailability.model.UserRole;
import com.doctoravailability.repo.AuthUserRepository;
import com.doctoravailability.repo.DoctorAvailabilityRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.HospitalRepository;
import com.doctoravailability.repo.PatientRepository;

@Component
@Order(20)
@ConditionalOnProperty(name = "app.bootstrap.enabled", havingValue = "true", matchIfMissing = true)
public class BootstrapDataLoader implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(BootstrapDataLoader.class);

	private final HospitalRepository hospitalRepository;
	private final DoctorRepository doctorRepository;
	private final DoctorAvailabilityRepository doctorAvailabilityRepository;
	private final PatientRepository patientRepository;
	private final AuthUserRepository authUserRepository;
	private final PasswordEncoder passwordEncoder;

	public BootstrapDataLoader(HospitalRepository hospitalRepository, DoctorRepository doctorRepository,
			DoctorAvailabilityRepository doctorAvailabilityRepository, PatientRepository patientRepository,
			AuthUserRepository authUserRepository, PasswordEncoder passwordEncoder) {
		this.hospitalRepository = hospitalRepository;
		this.doctorRepository = doctorRepository;
		this.doctorAvailabilityRepository = doctorAvailabilityRepository;
		this.patientRepository = patientRepository;
		this.authUserRepository = authUserRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(String... args) {
		List<Hospital> hospitals = ensureHospitals();
		List<Doctor> doctors = ensureDoctors(hospitals);
		ensureAvailability(doctors);
		List<Patient> patients = ensurePatients();
		ensureDemoAuthUsers(doctors, patients);
	}

	private List<Hospital> ensureHospitals() {
		if (hospitalRepository.count() > 0) {
			List<Hospital> existingHospitals = hospitalRepository.findAll();
			log.info("Bootstrap skipped for hospitals because data already exists: count={}", existingHospitals.size());
			return existingHospitals;
		}

		Hospital apollo = new Hospital();
		apollo.setHospitalName("Apollo Central Hospital");
		apollo.setAddress("MG Road, Secunderabad");
		apollo.setCity("Hyderabad");

		Hospital care = new Hospital();
		care.setHospitalName("Care City Hospital");
		care.setAddress("Banjara Hills Road No. 1");
		care.setCity("Hyderabad");

		Hospital yashoda = new Hospital();
		yashoda.setHospitalName("Yashoda Specialty Clinic");
		yashoda.setAddress("Somajiguda Main Road");
		yashoda.setCity("Hyderabad");

		List<Hospital> savedHospitals = hospitalRepository.saveAll(List.of(apollo, care, yashoda));
		log.info("Bootstrapped hospitals: count={}", savedHospitals.size());
		return savedHospitals;
	}

	private List<Doctor> ensureDoctors(List<Hospital> hospitals) {
		if (doctorRepository.count() > 0) {
			log.info("Bootstrap skipped for doctors because data already exists");
			return doctorRepository.findAll();
		}

		Hospital apollo = hospitals.get(0);
		Hospital care = hospitals.get(1);
		Hospital yashoda = hospitals.get(2);

		Doctor drAnanyaReddy = buildDoctor("Dr Ananya Reddy", "Cardiology", apollo);
		Doctor drVikramRao = buildDoctor("Dr Vikram Rao", "Cardiology", care);
		Doctor drNehaSharma = buildDoctor("Dr Neha Sharma", "Dermatology", yashoda);
		Doctor drArjunMenon = buildDoctor("Dr Arjun Menon", "Orthopedics", apollo);
		Doctor drMeeraKapoor = buildDoctor("Dr Meera Kapoor", "Pediatrics", care);

		List<Doctor> savedDoctors = doctorRepository
				.saveAll(List.of(drAnanyaReddy, drVikramRao, drNehaSharma, drArjunMenon, drMeeraKapoor));
		log.info("Bootstrapped doctors: count={}", savedDoctors.size());
		return savedDoctors;
	}

	private void ensureAvailability(List<Doctor> doctors) {
		if (doctorAvailabilityRepository.count() > 0) {
			log.info("Bootstrap skipped for doctor availability because data already exists");
			return;
		}

		LocalDate tomorrow = LocalDate.now().plusDays(1);
		LocalDate dayAfterTomorrow = LocalDate.now().plusDays(2);
		LocalDate threeDaysLater = LocalDate.now().plusDays(3);

		Doctor ananya = doctors.stream().filter(doctor -> "Dr Ananya Reddy".equals(doctor.getDoctorName())).findFirst()
				.orElseThrow();
		Doctor vikram = doctors.stream().filter(doctor -> "Dr Vikram Rao".equals(doctor.getDoctorName())).findFirst()
				.orElseThrow();
		Doctor neha = doctors.stream().filter(doctor -> "Dr Neha Sharma".equals(doctor.getDoctorName())).findFirst()
				.orElseThrow();
		Doctor arjun = doctors.stream().filter(doctor -> "Dr Arjun Menon".equals(doctor.getDoctorName())).findFirst()
				.orElseThrow();
		Doctor meera = doctors.stream().filter(doctor -> "Dr Meera Kapoor".equals(doctor.getDoctorName())).findFirst()
				.orElseThrow();

		List<DoctorAvailability> demoAvailability = List.of(
				buildAvailability(ananya, tomorrow, LocalTime.of(10, 0), LocalTime.of(13, 0), "available",
						"Available for consultation between 10 AM and 1 PM.", "admin"),
				buildAvailability(vikram, tomorrow, LocalTime.of(14, 0), LocalTime.of(18, 0), "available",
						"Available this afternoon for heart check-up consultations.", "admin"),
				buildAvailability(neha, dayAfterTomorrow, LocalTime.of(11, 0), LocalTime.of(15, 0), "available",
						"Available for skin and allergy consultations.", "admin"),
				buildAvailability(arjun, tomorrow, LocalTime.of(9, 0), LocalTime.of(12, 0), "unavailable",
						"Not available until tomorrow afternoon. Please choose another orthopedic doctor if needed.",
						"admin"),
				buildAvailability(meera, threeDaysLater, LocalTime.of(10, 30), LocalTime.of(13, 30), "available",
						"Available for child health visits and vaccination review.", "admin"));

		doctorAvailabilityRepository.saveAll(demoAvailability);
		log.info("Bootstrapped doctor availability: count={}", demoAvailability.size());
	}

	private List<Patient> ensurePatients() {
		if (patientRepository.count() > 0) {
			log.info("Bootstrap skipped for patients because data already exists");
			return patientRepository.findAll();
		}

		Patient kavya = new Patient();
		kavya.setPatientName("Kavya Srinivas");
		kavya.setMobileNumber("9876543210");
		kavya.setEmail("kavya.srinivas@example.com");
		kavya.setCity("Hyderabad");
		kavya.setPreferredNotificationType("SMS");
		kavya.setNotificationEnabled(true);

		Patient rahul = new Patient();
		rahul.setPatientName("Rahul Verma");
		rahul.setMobileNumber("9123456780");
		rahul.setEmail("rahul.verma@example.com");
		rahul.setCity("Hyderabad");
		rahul.setPreferredNotificationType("EMAIL");
		rahul.setNotificationEnabled(true);

		List<Patient> savedPatients = patientRepository.saveAll(List.of(kavya, rahul));
		log.info("Bootstrapped patients: count={}", savedPatients.size());
		return savedPatients;
	}

	private void ensureDemoAuthUsers(List<Doctor> doctors, List<Patient> patients) {
		Doctor demoDoctor = doctors.stream().filter(doctor -> "Dr Ananya Reddy".equals(doctor.getDoctorName()))
				.findFirst().orElse(null);
		Patient demoPatient = patients.stream().filter(patient -> "Kavya Srinivas".equals(patient.getPatientName()))
				.findFirst().orElse(null);

		if (demoDoctor != null && !authUserRepository.existsByUsername("doctor.demo")) {
			AuthUser doctorUser = new AuthUser();
			doctorUser.setUsername("doctor.demo");
			doctorUser.setPassword(passwordEncoder.encode("Doctor@123"));
			doctorUser.setRole(UserRole.DOCTOR);
			doctorUser.setDoctorId(demoDoctor.getId());
			doctorUser.setPatientId(null);
			doctorUser.setEnabled(true);
			authUserRepository.save(doctorUser);
			log.info("Bootstrapped demo doctor login: username=doctor.demo");
		}

		if (demoPatient != null && !authUserRepository.existsByUsername("patient.demo")) {
			AuthUser patientUser = new AuthUser();
			patientUser.setUsername("patient.demo");
			patientUser.setPassword(passwordEncoder.encode("Patient@123"));
			patientUser.setRole(UserRole.PATIENT);
			patientUser.setDoctorId(null);
			patientUser.setPatientId(demoPatient.getId());
			patientUser.setEnabled(true);
			authUserRepository.save(patientUser);
			log.info("Bootstrapped demo patient login: username=patient.demo");
		}
	}

	private Doctor buildDoctor(String name, String specialization, Hospital hospital) {
		Doctor doctor = new Doctor();
		doctor.setDoctorName(name);
		doctor.setSpecilazation(specialization);
		doctor.setHospitalId(hospital.getId());
		doctor.setHospitalName(hospital.getHospitalName());
		doctor.setCity(hospital.getCity());
		return doctor;
	}

	private DoctorAvailability buildAvailability(Doctor doctor, LocalDate date, LocalTime startTime, LocalTime endTime,
			String status, String patientMessage, String updatedBy) {
		DoctorAvailability availability = new DoctorAvailability();
		availability.setDoctorId(doctor.getId());
		availability.setDoctorName(doctor.getDoctorName());
		availability.setSpecilazation(doctor.getSpecilazation());
		availability.setHospitalName(doctor.getHospitalName());
		availability.setAvailableDate(date);
		availability.setStartTime(startTime);
		availability.setEndTime(endTime);
		availability.setAvailabilityStatus(status);
		availability.setPatientMessage(patientMessage);
		availability.setLastUpdatedTime(LocalDateTime.now());
		availability.setUpdatedBy(updatedBy);
		return availability;
	}
}

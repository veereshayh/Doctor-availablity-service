package com.doctoravailability.doctor;

import com.doctoravailability.doctor.dto.DoctorResponseDto;
import com.doctoravailability.doctor.dto.HospitalResponseDto;
import com.doctoravailability.doctor.model.Doctor;
import com.doctoravailability.doctor.model.Hospital;

public final class ApiMapper {

	private ApiMapper() {
	}

	public static DoctorResponseDto toDoctorResponse(Doctor doctor) {
		return new DoctorResponseDto(
				doctor.getId(),
				doctor.getDoctorName(),
				doctor.getSpecilazation(),
				doctor.getHospitalName(),
				doctor.getCity(),
				doctor.getHospitalId(),
				doctor.getPhotoFileName() != null ? "/doctor/" + doctor.getId() + "/photo" : null,
				doctor.getVerificationStatus(),
				doctor.getVerificationNotes());
	}

	public static HospitalResponseDto toHospitalResponse(Hospital hospital) {
		return new HospitalResponseDto(hospital.getId(), hospital.getHospitalName(), hospital.getAddress(),
				hospital.getCity());
	}
}

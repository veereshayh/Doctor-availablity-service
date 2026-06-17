package com.doctoravailability.admin.dto;

public record DoctorResponseDto(
		Long id,
		String doctorName,
		String specilazation,
		String hospitalName,
		String city,
		Long hospitalId,
		String doctorPhotoUrl,
		String verificationStatus,
		String verificationNotes) {
}

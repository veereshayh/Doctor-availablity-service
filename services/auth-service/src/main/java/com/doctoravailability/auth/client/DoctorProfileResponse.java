package com.doctoravailability.auth.client;

public record DoctorProfileResponse(
	Long id,
	String doctorName,
	String specilazation,
	String hospitalName,
	String city,
	Long hospitalId,
	String doctorPhotoUrl,
	String verificationStatus,
	String verificationNotes
) {
}

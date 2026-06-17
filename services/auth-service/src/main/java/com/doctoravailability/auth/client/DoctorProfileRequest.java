package com.doctoravailability.auth.client;

public record DoctorProfileRequest(
	String doctorName,
	String specilazation,
	String hospitalName,
	String city,
	Long hospitalId
) {
}

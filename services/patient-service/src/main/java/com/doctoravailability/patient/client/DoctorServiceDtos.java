package com.doctoravailability.patient.client;

import java.util.List;

public final class DoctorServiceDtos {

	private DoctorServiceDtos() {
	}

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

	public record HospitalResponseDto(Long id, String hospitalName, String address, String city) {
	}

	public record PagedResponseDto<T>(
			List<T> content,
			int page,
			int size,
			long totalElements,
			int totalPages,
			boolean last,
			String sortBy,
			String sortDir) {
	}
}

package com.doctoravailability.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorResponseDto {

	private Long id;
	private String doctorName;
	private String specilazation;
	private String hospitalName;
	private String city;
	private Long hospitalId;
	private String doctorPhotoUrl;
}

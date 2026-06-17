package com.doctoravailability.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HospitalResponseDto {

	private Long id;
	private String hospitalName;
	private String address;
	private String city;
}

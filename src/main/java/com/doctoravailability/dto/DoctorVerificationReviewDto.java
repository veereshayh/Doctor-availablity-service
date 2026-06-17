package com.doctoravailability.dto;

import java.time.LocalDateTime;

import com.doctoravailability.model.DoctorVerificationStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorVerificationReviewDto {

	private Long authUserId;
	private Long doctorId;
	private String username;
	private String doctorName;
	private String hospitalName;
	private String city;
	private DoctorVerificationStatus verificationStatus;
	private boolean doctorVerified;
	private String certificateFileName;
	private String verificationNotes;
	private LocalDateTime verifiedAt;
	private String verifiedBy;
}

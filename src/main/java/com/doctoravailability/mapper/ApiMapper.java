package com.doctoravailability.mapper;

import com.doctoravailability.dto.DoctorAvailabilityResponseDto;
import com.doctoravailability.dto.DoctorResponseDto;
import com.doctoravailability.dto.DoctorWeeklyScheduleResponseDto;
import com.doctoravailability.dto.HospitalResponseDto;
import com.doctoravailability.dto.NotificationLogResponseDto;
import com.doctoravailability.dto.PatientResponseDto;
import com.doctoravailability.dto.PatientSubscriptionResponseDto;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.model.DoctorWeeklySchedule;
import com.doctoravailability.model.Hospital;
import com.doctoravailability.model.NotificationLog;
import com.doctoravailability.model.Patient;
import com.doctoravailability.model.PatientSubscription;

public final class ApiMapper {

	private static final String DOCTOR_PHOTO_PATH_TEMPLATE = "/patient/doctors/%d/photo";

	private ApiMapper() {
	}

	public static HospitalResponseDto toHospitalResponse(Hospital hospital) {
		return new HospitalResponseDto(hospital.getId(), hospital.getHospitalName(), hospital.getAddress(),
				hospital.getCity());
	}

	public static DoctorResponseDto toDoctorResponse(Doctor doctor) {
		return new DoctorResponseDto(doctor.getId(), doctor.getDoctorName(), doctor.getSpecilazation(),
				doctor.getHospitalName(), doctor.getCity(), doctor.getHospitalId(), toDoctorPhotoUrl(doctor.getId()));
	}

	public static DoctorAvailabilityResponseDto toDoctorAvailabilityResponse(DoctorAvailability availability) {
		return new DoctorAvailabilityResponseDto(availability.getId(), availability.getDoctorId(),
				availability.getDoctorName(), availability.getSpecilazation(), availability.getHospitalName(), null, null,
				toDoctorPhotoUrl(availability.getDoctorId()), availability.getAvailableDate(), availability.getStartTime(),
				availability.getEndTime(),
				availability.getAvailabilityStatus(), availability.getPatientMessage(), availability.getLastUpdatedTime(),
				availability.getUpdatedBy());
	}

	public static DoctorWeeklyScheduleResponseDto toDoctorWeeklyScheduleResponse(DoctorWeeklySchedule schedule) {
		return new DoctorWeeklyScheduleResponseDto(schedule.getId(), schedule.getDoctorId(), schedule.getDayOfWeek(),
				schedule.getStartTime(), schedule.getEndTime(), schedule.isActive(), schedule.getPatientMessage(),
				schedule.getUpdatedAt(), schedule.getUpdatedBy());
	}

	public static String toDoctorPhotoUrl(Long doctorId) {
		return doctorId == null ? null : DOCTOR_PHOTO_PATH_TEMPLATE.formatted(doctorId);
	}

	public static PatientResponseDto toPatientResponse(Patient patient) {
		return new PatientResponseDto(patient.getId(), patient.getPatientName(), patient.getMobileNumber(),
				patient.getEmail(), patient.getCity(), patient.getPreferredNotificationType(),
				patient.isNotificationEnabled());
	}

	public static PatientSubscriptionResponseDto toPatientSubscriptionResponse(PatientSubscription subscription) {
		return new PatientSubscriptionResponseDto(subscription.getId(), subscription.getPatientId(),
				subscription.getDoctorId(), subscription.getDoctor() != null ? subscription.getDoctor().getDoctorName() : null,
				subscription.getHospitalName(), subscription.getSpecilazation(),
				subscription.getCity(), subscription.getRequiredDate(), subscription.isActive());
	}

	public static NotificationLogResponseDto toNotificationLogResponse(NotificationLog notificationLog) {
		return new NotificationLogResponseDto(notificationLog.getId(), notificationLog.getPatientId(),
				notificationLog.getPatientName(), notificationLog.getNotificationType(),
				notificationLog.getNotificationStatus(), notificationLog.getRecipientAddress(),
				notificationLog.getMessage(), notificationLog.getDoctorId(), notificationLog.getHospitalName(),
				notificationLog.getSpecilazation(), notificationLog.getCity(), notificationLog.getAvailableDate(),
				notificationLog.getSentAt(), notificationLog.getReadAt(), notificationLog.getReadAt() == null);
	}
}

package com.doctoravailability.auth.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Durable audit and recovery record for one doctor or patient registration.
 *
 * <p>This entity belongs to the Saga orchestrator in auth-service. It records
 * which distributed steps completed so the service can safely compensate a
 * partially completed registration after a downstream or database failure.</p>
 */
@Entity
@Table(name = "registration_saga")
public class RegistrationSaga {

	/** Globally unique Saga identifier forwarded to profile services. */
	@Id
	@Column(length = 36)
	private String id;

	/** Username being registered; also used to locate temporary auth data. */
	@Column(nullable = false, length = 50)
	private String username;

	/** Determines whether doctor-service or patient-service participates. */
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserRole role;

	/** Current forward or compensation stage of the Saga. */
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private RegistrationSagaStatus status;

	/** Identifier returned by the participating profile service. */
	@Column(name = "profile_id")
	private Long profileId;

	/** Identifier of the auth user created during this Saga. */
	@Column(name = "auth_user_id")
	private Long authUserId;

	/**
	 * Distinguishes profiles created by this Saga from pre-existing linked
	 * profiles. Only Saga-owned profiles may be deleted during compensation.
	 */
	@Column(name = "profile_created_by_saga", nullable = false)
	private boolean profileCreatedBySaga;

	/** Latest forward-flow or compensation error, truncated for safe storage. */
	@Column(name = "failure_reason", length = 1000)
	private String failureReason;

	/** Time at which orchestration started. */
	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	/** Time of the most recent state transition or retry. */
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	/** Optimistic-lock version preventing concurrent retry workers from overwriting state. */
	@Version
	private long version;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public UserRole getRole() {
		return role;
	}

	public void setRole(UserRole role) {
		this.role = role;
	}

	public RegistrationSagaStatus getStatus() {
		return status;
	}

	public void setStatus(RegistrationSagaStatus status) {
		this.status = status;
	}

	public Long getProfileId() {
		return profileId;
	}

	public void setProfileId(Long profileId) {
		this.profileId = profileId;
	}

	public Long getAuthUserId() {
		return authUserId;
	}

	public void setAuthUserId(Long authUserId) {
		this.authUserId = authUserId;
	}

	public boolean isProfileCreatedBySaga() {
		return profileCreatedBySaga;
	}

	public void setProfileCreatedBySaga(boolean profileCreatedBySaga) {
		this.profileCreatedBySaga = profileCreatedBySaga;
	}

	public String getFailureReason() {
		return failureReason;
	}

	public void setFailureReason(String failureReason) {
		this.failureReason = failureReason;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
}

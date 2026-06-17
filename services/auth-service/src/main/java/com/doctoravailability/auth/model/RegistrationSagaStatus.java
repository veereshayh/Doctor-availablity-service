package com.doctoravailability.auth.model;

/**
 * Represents each durable stage of the distributed registration transaction.
 *
 * <p>The values allow an interrupted registration to be inspected and allow
 * failed compensation calls to be retried without losing the original state.</p>
 */
public enum RegistrationSagaStatus {
	/** Saga record exists, but no remote profile has been created yet. */
	STARTED,
	/** Doctor or patient profile creation completed successfully. */
	PROFILE_CREATED,
	/** Authentication credentials were persisted successfully. */
	AUTH_CREATED,
	/** Profile, credentials, and initial session were all created. */
	COMPLETED,
	/** Rollback of already-completed Saga steps is currently running. */
	COMPENSATING,
	/** All applicable rollback operations completed successfully. */
	COMPENSATED,
	/** At least one rollback call failed and must be retried. */
	COMPENSATION_FAILED
}

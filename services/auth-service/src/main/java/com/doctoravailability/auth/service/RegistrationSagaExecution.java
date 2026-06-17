package com.doctoravailability.auth.service;

import com.doctoravailability.auth.model.AuthUser;

/**
 * Carries the identifiers produced by a successful forward Saga execution.
 *
 * @param sagaId durable Saga identifier needed to complete or compensate later
 * @param authUser persisted authentication user linked to the created profile
 */
public record RegistrationSagaExecution(String sagaId, AuthUser authUser) {
}

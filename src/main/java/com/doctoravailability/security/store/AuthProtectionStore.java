package com.doctoravailability.security.store;

import java.time.Instant;

public interface AuthProtectionStore {

	WindowCounterState incrementRateLimitCounter(String key, long windowSeconds);

	Long getLockedUntilEpochSeconds(String key);

	long incrementFailureCount(String key, long windowSeconds);

	void setLockedUntil(String key, Instant lockedUntil, long lockSeconds);

	void clearFailureState(String failureKey, String lockKey);

	record WindowCounterState(long count, long ttlSeconds) {
	}
}


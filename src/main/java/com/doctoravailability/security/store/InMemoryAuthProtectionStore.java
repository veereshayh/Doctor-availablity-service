package com.doctoravailability.security.store;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAuthProtectionStore implements AuthProtectionStore {

	private final ConcurrentHashMap<String, ExpiringCounter> counters = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<String, ExpiringValue> values = new ConcurrentHashMap<>();

	@Override
	public WindowCounterState incrementRateLimitCounter(String key, long windowSeconds) {
		long now = Instant.now().getEpochSecond();
		ExpiringCounter counter = counters.computeIfAbsent(key, k -> new ExpiringCounter(0, now + windowSeconds));
		synchronized (counter) {
			if (counter.expiresAtEpochSeconds <= now) {
				counter.count = 0;
				counter.expiresAtEpochSeconds = now + windowSeconds;
			}
			counter.count++;
			return new WindowCounterState(counter.count, Math.max(1, counter.expiresAtEpochSeconds - now));
		}
	}

	@Override
	public Long getLockedUntilEpochSeconds(String key) {
		ExpiringValue value = values.get(key);
		if (value == null) {
			return null;
		}
		long now = Instant.now().getEpochSecond();
		if (value.expiresAtEpochSeconds <= now) {
			values.remove(key);
			return null;
		}
		return value.value;
	}

	@Override
	public long incrementFailureCount(String key, long windowSeconds) {
		long now = Instant.now().getEpochSecond();
		ExpiringCounter counter = counters.computeIfAbsent(key, k -> new ExpiringCounter(0, now + windowSeconds));
		synchronized (counter) {
			if (counter.expiresAtEpochSeconds <= now) {
				counter.count = 0;
				counter.expiresAtEpochSeconds = now + windowSeconds;
			}
			counter.count++;
			return counter.count;
		}
	}

	@Override
	public void setLockedUntil(String key, Instant lockedUntil, long lockSeconds) {
		values.put(key, new ExpiringValue(lockedUntil.getEpochSecond(), Instant.now().getEpochSecond() + lockSeconds));
	}

	@Override
	public void clearFailureState(String failureKey, String lockKey) {
		counters.remove(failureKey);
		values.remove(lockKey);
	}

	private static final class ExpiringCounter {
		private long count;
		private long expiresAtEpochSeconds;

		private ExpiringCounter(long count, long expiresAtEpochSeconds) {
			this.count = count;
			this.expiresAtEpochSeconds = expiresAtEpochSeconds;
		}
	}

	private record ExpiringValue(long value, long expiresAtEpochSeconds) {
	}
}

package com.doctoravailability.security.store;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

public class RedisAuthProtectionStore implements AuthProtectionStore {

	private static final DefaultRedisScript<List> INCREMENT_WITH_TTL_SCRIPT = new DefaultRedisScript<>(
			"""
					local value = redis.call('INCR', KEYS[1])
					if value == 1 then
					  redis.call('EXPIRE', KEYS[1], tonumber(ARGV[1]))
					end
					local ttl = redis.call('TTL', KEYS[1])
					return {value, ttl}
					""",
			List.class);

	private final StringRedisTemplate redisTemplate;

	public RedisAuthProtectionStore(StringRedisTemplate redisTemplate) {
		this.redisTemplate = redisTemplate;
	}

	@Override
	public WindowCounterState incrementRateLimitCounter(String key, long windowSeconds) {
		List result = redisTemplate.execute(INCREMENT_WITH_TTL_SCRIPT, List.of(key), String.valueOf(windowSeconds));
		long count = extractLong(result, 0);
		long ttl = Math.max(1, extractLong(result, 1));
		return new WindowCounterState(count, ttl);
	}

	@Override
	public Long getLockedUntilEpochSeconds(String key) {
		String value = redisTemplate.opsForValue().get(key);
		return value != null ? Long.parseLong(value) : null;
	}

	@Override
	public long incrementFailureCount(String key, long windowSeconds) {
		List result = redisTemplate.execute(INCREMENT_WITH_TTL_SCRIPT, List.of(key), String.valueOf(windowSeconds));
		return extractLong(result, 0);
	}

	@Override
	public void setLockedUntil(String key, Instant lockedUntil, long lockSeconds) {
		redisTemplate.opsForValue().set(key, String.valueOf(lockedUntil.getEpochSecond()), Duration.ofSeconds(lockSeconds));
	}

	@Override
	public void clearFailureState(String failureKey, String lockKey) {
		redisTemplate.delete(List.of(failureKey, lockKey));
	}

	private long extractLong(List result, int index) {
		if (result == null || result.size() <= index || result.get(index) == null) {
			return 0;
		}
		Object value = result.get(index);
		if (value instanceof Number number) {
			return number.longValue();
		}
		return Long.parseLong(value.toString());
	}
}

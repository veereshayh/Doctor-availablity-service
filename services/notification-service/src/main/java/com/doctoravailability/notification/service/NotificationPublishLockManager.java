package com.doctoravailability.notification.service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.stereotype.Component;

@Component
public class NotificationPublishLockManager {

	private final ConcurrentMap<Long, ReentrantLock> locksByDoctorId = new ConcurrentHashMap<>();

	public PublishLock acquire(Long doctorId, Duration timeout) throws InterruptedException {
		Long lockKey = doctorId != null ? doctorId : -1L;
		ReentrantLock lock = locksByDoctorId.computeIfAbsent(lockKey, ignored -> new ReentrantLock(true));
		boolean acquired = lock.tryLock(timeout.toMillis(), TimeUnit.MILLISECONDS);
		return new PublishLock(lockKey, lock, acquired);
	}

	public final class PublishLock implements AutoCloseable {

		private final Long lockKey;
		private final ReentrantLock lock;
		private final boolean acquired;

		private PublishLock(Long lockKey, ReentrantLock lock, boolean acquired) {
			this.lockKey = lockKey;
			this.lock = lock;
			this.acquired = acquired;
		}

		public boolean isAcquired() {
			return acquired;
		}

		@Override
		public void close() {
			if (!acquired) {
				return;
			}
			lock.unlock();
			if (!lock.isLocked() && !lock.hasQueuedThreads()) {
				locksByDoctorId.remove(lockKey, lock);
			}
		}
	}
}

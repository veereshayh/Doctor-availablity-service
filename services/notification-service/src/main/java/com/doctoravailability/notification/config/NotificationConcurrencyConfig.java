package com.doctoravailability.notification.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationConcurrencyConfig {

	@Bean(destroyMethod = "shutdown")
	ExecutorService notificationExecutorService(
			@Value("${notification.delivery.async.pool-size:6}") int poolSize) {
		int safePoolSize = Math.max(2, poolSize);
		return Executors.newFixedThreadPool(safePoolSize, new NotificationThreadFactory());
	}

	private static class NotificationThreadFactory implements ThreadFactory {

		private final AtomicInteger counter = new AtomicInteger(1);

		@Override
		public Thread newThread(Runnable runnable) {
			Thread thread = new Thread(runnable, "notification-worker-" + counter.getAndIncrement());
			thread.setDaemon(false);
			return thread;
		}
	}
}

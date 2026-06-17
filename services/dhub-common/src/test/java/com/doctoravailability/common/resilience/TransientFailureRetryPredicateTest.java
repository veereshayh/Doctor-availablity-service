package com.doctoravailability.common.resilience;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.server.ResponseStatusException;

class TransientFailureRetryPredicateTest {

	private final TransientFailureRetryPredicate predicate = new TransientFailureRetryPredicate();

	@Test
	void retriesTemporaryServerAndNetworkFailures() {
		assertThat(predicate.test(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE))).isTrue();
		assertThat(predicate.test(new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS))).isTrue();
		assertThat(predicate.test(new IOException("connection reset"))).isTrue();
		assertThat(predicate.test(new RuntimeException(new TimeoutException("timed out")))).isTrue();
		assertThat(predicate.test(new HttpServerErrorException(HttpStatus.BAD_GATEWAY))).isTrue();
	}

	@Test
	void doesNotRetryClientOrBusinessFailures() {
		assertThat(predicate.test(new ResponseStatusException(HttpStatus.BAD_REQUEST))).isFalse();
		assertThat(predicate.test(new ResponseStatusException(HttpStatus.UNAUTHORIZED))).isFalse();
		assertThat(predicate.test(new ResponseStatusException(HttpStatus.NOT_FOUND))).isFalse();
		assertThat(predicate.test(new IllegalArgumentException("invalid input"))).isFalse();
	}
}

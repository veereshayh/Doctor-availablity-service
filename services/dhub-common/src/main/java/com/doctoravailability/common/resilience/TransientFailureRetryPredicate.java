package com.doctoravailability.common.resilience;

import java.io.IOException;
import java.util.concurrent.TimeoutException;
import java.util.function.Predicate;

import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import feign.FeignException;
import feign.RetryableException;

/**
 * Allows retries only for failures that are likely to be temporary.
 *
 * <p>Validation, authorization, not-found, and other client errors return
 * {@code false}. Network errors, timeouts, HTTP 5xx responses, and HTTP 429
 * responses return {@code true}.</p>
 */
public class TransientFailureRetryPredicate implements Predicate<Throwable> {

	@Override
	public boolean test(Throwable throwable) {
		Throwable failure = unwrap(throwable);
		if (failure instanceof RetryableException || failure instanceof IOException
				|| failure instanceof TimeoutException) {
			return true;
		}
		if (failure instanceof ResponseStatusException exception) {
			HttpStatusCode status = exception.getStatusCode();
			return status.is5xxServerError() || status.value() == 429;
		}
		if (failure instanceof RestClientResponseException exception) {
			HttpStatusCode status = exception.getStatusCode();
			return status.is5xxServerError() || status.value() == 429;
		}
		if (failure instanceof FeignException exception) {
			return exception.status() < 0 || exception.status() == 429 || exception.status() >= 500;
		}
		return false;
	}

	private Throwable unwrap(Throwable throwable) {
		Throwable current = throwable;
		while (current != null && current.getCause() != null && current.getCause() != current) {
			current = current.getCause();
		}
		return current == null ? throwable : current;
	}
}

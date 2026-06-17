package com.doctoravailability.common.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Validates the shared secret used for service-to-service endpoints that must
 * not be callable as normal public APIs.
 *
 * <p>The comparison is performed with {@link MessageDigest#isEqual(byte[], byte[])}
 * to avoid a simple character-by-character comparison that can leak timing
 * information.</p>
 */
public final class InternalServiceTokenVerifier {

	/** HTTP header carrying the internal service credential. */
	public static final String HEADER_NAME = "X-Internal-Service-Token";

	private InternalServiceTokenVerifier() {
	}

	/**
	 * Confirms that the caller supplied the configured internal service token.
	 *
	 * @param expectedToken token configured by the receiving service
	 * @param providedToken token supplied by the calling service
	 * @throws ResponseStatusException with HTTP 403 when either token is missing
	 *                                 or the values do not match
	 */
	public static void verify(String expectedToken, String providedToken) {
		if (expectedToken == null || expectedToken.isBlank() || providedToken == null
				|| !MessageDigest.isEqual(expectedToken.getBytes(StandardCharsets.UTF_8),
						providedToken.getBytes(StandardCharsets.UTF_8))) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid internal service token");
		}
	}
}

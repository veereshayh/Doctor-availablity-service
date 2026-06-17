package com.doctoravailability.common.web;

import org.slf4j.MDC;

public final class RequestCorrelation {

	public static final String REQUEST_ID_HEADER = "X-Request-Id";
	public static final String REQUEST_ID_ATTRIBUTE = "requestId";
	public static final String REQUEST_PATH_MDC_KEY = "requestPath";
	public static final String REQUEST_METHOD_MDC_KEY = "requestMethod";

	private static final InheritableThreadLocal<String> REQUEST_ID_CONTEXT = new InheritableThreadLocal<>();

	private RequestCorrelation() {
	}

	public static String currentRequestId() {
		String requestId = MDC.get(REQUEST_ID_ATTRIBUTE);
		return requestId != null && !requestId.isBlank() ? requestId : REQUEST_ID_CONTEXT.get();
	}

	static void bind(String requestId, String path, String method) {
		REQUEST_ID_CONTEXT.set(requestId);
		MDC.put(REQUEST_ID_ATTRIBUTE, requestId);
		MDC.put(REQUEST_PATH_MDC_KEY, path);
		MDC.put(REQUEST_METHOD_MDC_KEY, method);
	}

	static void clear() {
		REQUEST_ID_CONTEXT.remove();
		MDC.remove(REQUEST_ID_ATTRIBUTE);
		MDC.remove(REQUEST_PATH_MDC_KEY);
		MDC.remove(REQUEST_METHOD_MDC_KEY);
	}
}

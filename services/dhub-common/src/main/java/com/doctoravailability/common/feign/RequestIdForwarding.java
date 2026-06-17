package com.doctoravailability.common.feign;

import com.doctoravailability.common.web.RequestCorrelation;

import feign.RequestTemplate;

public final class RequestIdForwarding {

	private RequestIdForwarding() {
	}

	public static void apply(RequestTemplate template) {
		String requestId = RequestCorrelation.currentRequestId();
		if (requestId != null && !requestId.isBlank() && !template.headers().containsKey(RequestCorrelation.REQUEST_ID_HEADER)) {
			template.header(RequestCorrelation.REQUEST_ID_HEADER, requestId);
		}
	}
}

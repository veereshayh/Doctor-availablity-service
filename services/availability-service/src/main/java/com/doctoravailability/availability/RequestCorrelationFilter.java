package com.doctoravailability.availability;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.doctoravailability.common.web.RequestCorrelation;
import com.doctoravailability.common.web.RequestCorrelationFilterSupport;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestCorrelationFilter extends RequestCorrelationFilterSupport {

	public static final String REQUEST_ID_HEADER = RequestCorrelation.REQUEST_ID_HEADER;

	public static String currentRequestId() {
		return RequestCorrelation.currentRequestId();
	}
}

package com.doctoravailability.notification.dto;

import java.util.List;

public record PagedResponseDto<T>(
		List<T> content,
		int page,
		int size,
		long totalElements,
		int totalPages,
		boolean first,
		boolean last,
		String sortBy,
		String sortDir) {
}

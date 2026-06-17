package com.doctoravailability.patient;

import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.doctoravailability.patient.dto.PagedResponseDto;

public final class PaginationUtils {

	private PaginationUtils() {
	}

	public static Pageable createPageable(Integer page, Integer size, String sortBy, String sortDir) {
		int safePage = page != null && page >= 0 ? page : 0;
		int safeSize = size != null && size > 0 && size <= 100 ? size : 10;
		Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
		return PageRequest.of(safePage, safeSize, Sort.by(direction, sortBy == null || sortBy.isBlank() ? "id" : sortBy));
	}

	public static <T, R> PagedResponseDto<R> toPagedResponse(Page<T> page, Function<T, R> mapper, String sortBy,
			String sortDir) {
		return new PagedResponseDto<>(page.getContent().stream().map(mapper).toList(), page.getNumber(), page.getSize(),
				page.getTotalElements(), page.getTotalPages(), page.isLast(), sortBy, sortDir);
	}
}

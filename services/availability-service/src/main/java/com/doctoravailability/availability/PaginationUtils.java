package com.doctoravailability.availability;

import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.doctoravailability.availability.dto.PagedResponseDto;

public final class PaginationUtils {

	private PaginationUtils() {
	}

	public static Pageable createPageable(int page, int size, String sortBy, String sortDir) {
		Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
		return PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by(direction, sortBy));
	}

	public static <T, R> PagedResponseDto<R> toPagedResponse(Page<T> page, Function<T, R> mapper, String sortBy,
			String sortDir) {
		return new PagedResponseDto<>(page.getContent().stream().map(mapper).toList(), page.getNumber(),
				page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast(), sortBy, sortDir);
	}
}

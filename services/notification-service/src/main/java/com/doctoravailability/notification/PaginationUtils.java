package com.doctoravailability.notification;

import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.doctoravailability.notification.dto.PagedResponseDto;

public final class PaginationUtils {

	private PaginationUtils() {
	}

	public static Pageable createPageable(Integer page, Integer size, String sortBy, String sortDir) {
		Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
		return PageRequest.of(page == null ? 0 : page, size == null ? 10 : size, Sort.by(direction, sortBy));
	}

	public static <T, R> PagedResponseDto<R> toPagedResponse(Page<T> page, Function<T, R> mapper, String sortBy,
			String sortDir) {
		return new PagedResponseDto<>(page.getContent().stream().map(mapper).toList(), page.getNumber(), page.getSize(),
				page.getTotalElements(), page.getTotalPages(), page.isFirst(), page.isLast(), sortBy, sortDir);
	}
}

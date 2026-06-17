package com.doctoravailability.util;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.doctoravailability.dto.PagedResponseDto;

public final class PaginationUtils {

	private static final int DEFAULT_PAGE = 0;
	private static final int DEFAULT_SIZE = 10;
	private static final int MAX_SIZE = 100;

	private PaginationUtils() {
	}

	public static Pageable createPageable(Integer page, Integer size, String sortBy, String sortDir) {
		int resolvedPage = page == null || page < 0 ? DEFAULT_PAGE : page;
		int resolvedSize = size == null || size <= 0 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
		String resolvedSortBy = sortBy == null || sortBy.isBlank() ? "id" : sortBy;
		Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
		return PageRequest.of(resolvedPage, resolvedSize, Sort.by(direction, resolvedSortBy));
	}

	public static <T, R> PagedResponseDto<R> toPagedResponse(Page<T> page, Function<T, R> mapper, String sortBy,
			String sortDir) {
		List<R> content = page.getContent().stream().map(mapper).toList();
		return new PagedResponseDto<>(content, page.getNumber(), page.getSize(), page.getTotalElements(),
				page.getTotalPages(), page.isLast(), sortBy == null || sortBy.isBlank() ? "id" : sortBy,
				"desc".equalsIgnoreCase(sortDir) ? "desc" : "asc");
	}
}

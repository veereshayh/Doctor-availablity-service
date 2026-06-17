package com.doctoravailability.admin.dto;

import java.util.List;

public record AdminUserPageDto(
		List<AdminUserDto> content,
		long totalElements,
		int totalPages,
		int page,
		int size) {
}

package com.doctoravailability.auth.dto;

import jakarta.validation.constraints.NotNull;

public record UserEnabledRequest(@NotNull Boolean enabled) {
}

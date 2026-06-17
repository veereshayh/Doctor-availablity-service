package com.doctoravailability.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LettersAndSpacesValidator implements ConstraintValidator<LettersAndSpaces, String> {

	private static final String LETTERS_AND_SPACES_PATTERN = "^[\\p{L} ]+$";

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null || value.isBlank()) {
			return true;
		}
		return value.trim().matches(LETTERS_AND_SPACES_PATTERN);
	}
}

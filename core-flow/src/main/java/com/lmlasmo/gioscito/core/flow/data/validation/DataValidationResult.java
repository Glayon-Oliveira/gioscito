package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class DataValidationResult {

	@NonNull private List<FieldDataValidationError> errors;
	
	public DataValidationResult(FieldDataValidationError... errors) {
		this.errors = List.of(errors);
	}
	
	public boolean successful() {
		return errors.isEmpty();
	}
	
	public DataValidationResult merge(DataValidationResult result) {
		List<FieldDataValidationError> errors = new ArrayList<>();
		errors.addAll(this.errors);
		errors.addAll(result.errors);
		
		return new DataValidationResult(errors);
	}
	
	public static DataValidationResult ok() {
		return new DataValidationResult(List.of());
	}
	
	public static DataValidationResult fail(FieldDataValidationError... errors) {
		return new DataValidationResult(errors);
	}
	
	public static DataValidationResult fail(List<FieldDataValidationError> errors) {
		return new DataValidationResult(errors);
	}
	
}

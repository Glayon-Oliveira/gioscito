package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import lombok.Getter;
import lombok.NonNull;

@Getter
public class PipeComponentResult<T> {

	private T value;
	private Set<PipeComponentError> errors = Set.of();
	
	public PipeComponentResult(T value) {
		this.value = value;
	}
	
	public PipeComponentResult(@NonNull PipeComponentError error) {
		this.errors = Set.of(error);
	}
	
	public PipeComponentResult(@NonNull Set<PipeComponentError> errors) {
		this.errors = errors;
	}
	
	public boolean isSuccessful() {
		return errors.isEmpty();
	}
	
	public boolean isFailure() {
		return !isSuccessful();
	}
	
	public PipeComponentResult<T> merge(PipeComponentResult<T> result) {
		Set<PipeComponentError> errors = new LinkedHashSet<>();
		errors.addAll(this.errors);
		errors.addAll(result.getErrors());
		
		return errors.isEmpty()
				? new PipeComponentResult<>(result.value)
				: new PipeComponentResult<>(errors);
	}
	
	public static <T> PipeComponentResult<T> ok(T value) {
		return new PipeComponentResult<>(value);
	}
	
	public static <T> PipeComponentResult<T> fail(PipeComponentError error) {
		return new PipeComponentResult<>(Set.of(error));
	}
	
	public static <T> PipeComponentResult<T> fail(String name, String message) {
		return new PipeComponentResult<>(Set.of(new PipeComponentError(name, message)));
	}
	
	public static <T> PipeComponentResult<T> fail(Set<PipeComponentError> errors) {
		return new PipeComponentResult<>(errors);
	}
	
}

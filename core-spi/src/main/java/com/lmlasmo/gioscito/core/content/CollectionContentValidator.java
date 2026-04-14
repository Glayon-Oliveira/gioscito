package com.lmlasmo.gioscito.core.content;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.content.model.ResourceContentValidator;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentValidator {

	@Getter private String name;
	
	private FieldContentValidatorCompositeMap fieldValidators;
	private Set<ResourceContentValidator> resourceValidators;
	
	@NonNull
	public CollectionContentValidator(String name, FieldContentValidatorCompositeMap fieldValidators,
			Set<ResourceContentValidator> resourceValidators) {
		
		this.name = name;
		this.resourceValidators = resourceValidators;
		this.fieldValidators = fieldValidators;
	}
	
	public void validateByFields(Map<String, Object> content) {
		Set<Supplier<FieldValidationResult>> validateProperties = new LinkedHashSet<>();
		Set<Supplier<FieldValidationResult>> validateConstraints = new LinkedHashSet<>();
		
		content.forEach((k, v) -> {
			FieldContentValidatorComposite validator = fieldValidators.get(k);
			
			validateProperties.add(() -> validator.validateProperties(v));
			validateConstraints.add(() -> validator.validateConstraints(v));
		});
		
		validate(validateProperties);
		validate(validateConstraints);
	}
	
	public void validateByResources(Map<String, Object> content) {
		resourceValidators.forEach(v -> v.validate(content));
	}
	
	private void validate(Set<Supplier<FieldValidationResult>> suppliers) {
		Set<FieldValidationResult> results = suppliers.stream()
				.map(Supplier::get)
				.collect(Collectors.toSet());
		
		if(!results.isEmpty()) {
			throw new CollectionContentValidationException(results);
		}
	}
	
}

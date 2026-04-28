package com.lmlasmo.gioscito.core.content;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.model.AttributeContentValidator;
import com.lmlasmo.gioscito.core.content.model.AttributeValidationResult;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.content.model.ResourceContentValidator;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentValidator {

	@Getter private String name;
	
	@NonNull private FieldContentValidatorCompositeMap fieldValidators;
	@NonNull private Set<AttributeContentValidator> attributeValidators;
	@NonNull private Set<ResourceContentValidator> resourceValidators;
	
	public void validateByFields(Content content) {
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
	
	public void validateByResources(Content content) {
		resourceValidators.forEach(v -> v.validate(content));
	}
	
	public AttributeValidationResult validateByAttributes(Content content) {
		return this.attributeValidators.stream()
				.map(v -> v.validate(content))
				.reduce(AttributeValidationResult.ok(), AttributeValidationResult::merge);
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

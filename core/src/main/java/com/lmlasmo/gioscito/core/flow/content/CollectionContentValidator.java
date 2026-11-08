package com.lmlasmo.gioscito.core.flow.content;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentValidator {

	@Getter private String name;
	
	@NonNull private FieldContentValidatorCompositeMap fieldValidators;
	@NonNull private Set<AttributeContentValidator> attributeValidators;
	
	public void validateByFields(Content content) {
		Set<Supplier<FieldValidationResult>> validateProperties = new LinkedHashSet<>();
		Set<Supplier<FieldValidationResult>> validateConstraints = new LinkedHashSet<>();
		
		content.forEach((k, v) -> {
			FieldContentValidatorComposite validator = fieldValidators.get(k);
			
			if(validator == null) return;
			
			validateProperties.add(() -> validator.validateProperties(v));
			validateConstraints.add(() -> validator.validateConstraints(v));
		});
		
		validate(validateProperties);
		validate(validateConstraints);
	}
	
	public void validateByFields(UpdateContent content) {
		Set<Supplier<FieldValidationResult>> validateProperties = new LinkedHashSet<>();
		Set<Supplier<FieldValidationResult>> validateConstraints = new LinkedHashSet<>();
		
		SetterUpdateContent setter = content.getSetter();
		
		setter.forEach((k, v) -> {
			FieldContentValidatorComposite validator = fieldValidators.get(k);
			
			if(validator == null) return;
			
			validateProperties.add(() -> validator.validateProperties(v));
			validateConstraints.add(() -> validator.validateConstraints(v));
		});
		
		validate(validateProperties);
		validate(validateConstraints);
	}
	
	public AttributeValidationResult validateByAttributes(Content content) {
		return this.attributeValidators.stream()
				.map(v -> v.validate(content))
				.reduce(AttributeValidationResult.ok(), AttributeValidationResult::merge);
	}
	
	public AttributeValidationResult validateByAttributes(UpdateContent content) {
		return this.attributeValidators.stream()
				.map(v -> v.validate(content))
				.reduce(AttributeValidationResult.ok(), AttributeValidationResult::merge);
	}
	
	private void validate(Set<Supplier<FieldValidationResult>> suppliers) {
		Set<FieldValidationResult> results = suppliers.stream()
				.map(Supplier::get)
				.filter(FieldValidationResult::failure)
				.collect(Collectors.toSet());
		
		if(!results.isEmpty()) {
			throw new CollectionContentValidationException(results);
		}
	}
	
}

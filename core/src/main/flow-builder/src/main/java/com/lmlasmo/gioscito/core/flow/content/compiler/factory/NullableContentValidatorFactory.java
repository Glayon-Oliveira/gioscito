package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import com.lmlasmo.gioscito.core.flow.content.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationError;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.DefaultPropertyOption;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.NullableConstraint;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NullableContentValidatorFactory {
	
	static NullableConstraint extractNullableConstraint(FieldSchema fieldSchema) {
		return fieldSchema.getConstraints()
				.stream()
				.filter(NullableConstraint.class::isInstance)
				.map(NullableConstraint.class::cast)
				.findFirst()
				.orElse(null);
	}
	
	public static boolean supports(FieldSchema fieldSchema) {
		return extractNullableConstraint(fieldSchema) != null;
	}
	
	public static FieldConstraintContentValidator create(FieldSchema fieldSchema, ConstraintContentValidatorFactory factory) {
		NullableConstraint nullable = extractNullableConstraint(fieldSchema);
		
		FieldConstraintContentValidator validator = (factory != null)
				? factory.create(fieldSchema)
				: null;
		
		if(nullable == null) {
			return validator;
		}
		
		DefaultPropertyOption option = DefaultContentTransformerFactory.extractDefaultPropertyOption(fieldSchema);
		
		return value -> {
			if(value == null && !nullable.isNullable()) {
				if(option != null) {
					return FieldValidationResult.ok();
				}else {
					return FieldValidationResult.fail(new FieldValidationError(
							"Nullable", "The value must be not null"
							));
				}
			}
			
			return (validator != null)
					? validator.validate(value)
					: FieldValidationResult.ok();
		};
	}
	
	public static FieldPropertyContentValidator create(FieldSchema fieldSchema, PropertyContentValidatorFactory factory) {
		NullableConstraint nullable = extractNullableConstraint(fieldSchema);
		
		FieldPropertyContentValidator validator = (factory != null)
				? factory.create(fieldSchema)
				: null;
		
		if(nullable == null) {
			return validator;
		}
		
		DefaultPropertyOption option = DefaultContentTransformerFactory.extractDefaultPropertyOption(fieldSchema);
		
		return value -> {
			if(value == null && !nullable.isNullable()) {
				if(option != null) {
					return FieldValidationResult.ok();
				}else {
					return FieldValidationResult.fail(new FieldValidationError(
							"Nullable", "The value must be not null"
							));
				}
			}
			
			return (validator != null)
					? validator.validate(value)
					: FieldValidationResult.ok();
		};
	}
	
}

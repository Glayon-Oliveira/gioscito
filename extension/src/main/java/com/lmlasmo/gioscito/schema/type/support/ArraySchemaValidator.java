package com.lmlasmo.gioscito.schema.type.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaValidator;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ArraySchemaValidator implements FieldSchemaValidator {
	
	@NonNull private ComponentValidatorRegistry registry;

	@Override
	public ComponentValidationResult validate(FullSchema fullSchema) {
		ComponentValidationResult collectionResult = fullSchema.getCollections()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.filter(f -> f.getType() instanceof ArrayType)
				.map(f -> validate(fullSchema, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		ComponentValidationResult structResult = fullSchema.getStructs()
				.stream()
				.flatMap(t -> t.getFields().stream())
				.filter(f -> f.getType() instanceof ArrayType)
				.map(f -> validate(fullSchema, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		return collectionResult.merge(structResult);
	}

	@Override
	public ComponentValidationResult validate(FullSchema schema, FieldSchema fieldSchema) {
		if(fieldSchema.getType() instanceof ArrayType arrayType) {
			FieldSchema pseudeFieldSchema = new FieldSchema(
					fieldSchema.getName(),
					arrayType.getSubType(), 
					fieldSchema.getProperties(),
					fieldSchema.getConstraints()
				);
			
			ComponentValidationResult result = registry.getValidators().stream()
					.filter(FieldSchemaValidator.class::isInstance)
					.map(FieldSchemaValidator.class::cast)
					.map(v -> v.validate(schema, pseudeFieldSchema))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			if(result.isFailure()) {
				ComponentValidationError error = new ComponentValidationError(
						"Field '" + fieldSchema.getName() + "'",
						"Validation of subtype '" + arrayType.getSubType().getName() + " 'is failure"
					);
				
				return new ComponentValidationResult(Set.of(error))
						.merge(result);
			}
		}
		
		return ComponentValidationResult.ok();
	}

}

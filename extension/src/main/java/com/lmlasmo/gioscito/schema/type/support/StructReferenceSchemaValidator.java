package com.lmlasmo.gioscito.schema.type.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaValidator;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;
import com.lmlasmo.gioscito.schema.type.StructReferenceType;

public class StructReferenceSchemaValidator implements FieldSchemaValidator {
	
	@Override
	public ComponentValidationResult validate(FullSchema fullSchema) {
		ComponentValidationResult collectionResult = fullSchema.getCollections()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.filter(f -> f.getType() instanceof StructReferenceType)
				.map(f -> validate(fullSchema, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		ComponentValidationResult structResult = fullSchema.getStructs()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.filter(f -> f.getType() instanceof StructReferenceType)
				.map(f -> validate(fullSchema, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		return collectionResult.merge(structResult);
	}

	@Override
	public ComponentValidationResult validate(FullSchema schema, FieldSchema fieldSchema) {
		if(fieldSchema.getType() instanceof StructReferenceType structType) {
			boolean existsReference = schema.getStructs()
					.stream()
					.map(StructSchema::getName)
					.anyMatch(structType.getStructName()::equals);
			
			if(!existsReference) {
				ComponentValidationError error = new ComponentValidationError(
						"Field '"+ fieldSchema.getName() +"'",
						"Struct '" + structType.getStructName() + "' not found"
						);
				
				return new ComponentValidationResult(Set.of(error));
			}
		}
		
		return ComponentValidationResult.ok();
	}

}

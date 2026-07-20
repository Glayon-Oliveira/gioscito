package com.lmlasmo.gioscito.schema.type.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaValidator;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;

public class CollectionReferenceSchemaValidator implements FieldSchemaValidator {

	@Override
	public ComponentValidationResult validate(FullSchema schema) {
		ComponentValidationResult result = verifyStructs(schema.getStructs());
		
		if(result.isFailure()) {
			return result;
		}
		
		result = schema.getCollections()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.map(f -> validate(schema, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		return result;
	}

	@Override
	public ComponentValidationResult validate(FullSchema schema, FieldSchema fieldSchema) {
		ComponentValidationResult result = verifyStructs(schema.getStructs());
		
		if(result.isSuccessful() && fieldSchema.getType() instanceof CollectionReferenceType reference) {
			boolean hasCollection = schema.getCollections()
					.stream()
					.anyMatch(c -> reference.getCollectionName().equals(c.getName()));
			
			if(!hasCollection) {
				result = ComponentValidationResult.fail(new ComponentValidationError(
						"Collection Reference", "Collection '%s' not found".formatted(reference.getCollectionName()))
						);
			}
		}
		
		return result;
	}
	
	private ComponentValidationResult verifyStructs(Set<StructSchema> structs) {
		for(StructSchema struct: structs) {
			boolean hasReference = struct.getFields()
					.stream()
					.anyMatch(f -> f.getType() instanceof CollectionReferenceType);
			
			if(hasReference) {
				return ComponentValidationResult.fail(new ComponentValidationError(
						"Collection Reference", "Collection reference cannot be defined in structs")
						);
			}
		}
		
		return ComponentValidationResult.ok();
	}
	
}
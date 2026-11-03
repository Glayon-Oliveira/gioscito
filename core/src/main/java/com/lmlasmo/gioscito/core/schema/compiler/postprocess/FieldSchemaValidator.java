package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.BiConsumer;

import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;

public interface FieldSchemaValidator extends ComponentValidator {

	public ComponentValidationResult validate(FullSchema schema, FieldSchema fieldSchema);
	
	@Override
	default ComponentValidationResult validate(FullSchema schema) {
		Set<ComponentValidationError> errors = new LinkedHashSet<>();
		
		BiConsumer<Set<FieldSchema>, String> validateFields = (fs, prefixName) -> {
			fs.stream()
			.map(f -> validate(schema, f))
			.filter(ComponentValidationResult::isFailure)
			.flatMap(r -> r.getErrors().stream())
			.map(er -> {
				String errorName = prefixName + er.getName();
				return new ComponentValidationError(errorName, er.getMessage());
			})
			.forEach(errors::add);
		};
		
		for(CollectionSchema collection: schema.getCollections()) {
			validateFields.accept(
					collection.getFields(),
					"Collection '" + collection.getName() + "': "
					);
		}
		
		for(StructSchema struct: schema.getStructs()) {
			validateFields.accept(
					struct.getFields(),
					"Struct '" + struct.getName() + "': "
					);
		}
		
		return new ComponentValidationResult(errors);
	}
	
}

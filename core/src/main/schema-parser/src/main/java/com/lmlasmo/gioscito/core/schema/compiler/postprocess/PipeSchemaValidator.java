package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import static com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult.ok;

import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.PipeSchema;

public interface PipeSchemaValidator extends ComponentValidator {
	
	@Override
	default ComponentValidationResult validate(FullSchema schema) {
		return schema.getPipes()
				.stream()
				.map(p -> validate(schema, p))
				.reduce(ok(), ComponentValidationResult::merge);
	}

	public ComponentValidationResult validate(FullSchema schema, PipeSchema pipe);
	
}

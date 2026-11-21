package com.lmlasmo.gioscito.schema.resource.support;

import static com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult.fail;
import static com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult.ok;

import java.util.Map.Entry;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.data.CRUDOperationType;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidator;
import com.lmlasmo.gioscito.schema.resource.CRUDResourceProperty;
import com.lmlasmo.gioscito.schema.resource.CRUDResourceProperty.Pair;

public class CRUDResourceValidator implements ComponentValidator {

	@Override
	public ComponentValidationResult validate(FullSchema schema) {
		return schema.getResources()
				.stream()
				.flatMap(r -> r.getProperties().stream())
				.filter(CRUDResourceProperty.class::isInstance)
				.map(CRUDResourceProperty.class::cast)
				.findFirst()
				.map(rp -> validate(schema, rp))
				.orElse(ok());
	}
	
	private ComponentValidationResult validate(FullSchema schema, CRUDResourceProperty property) {
		ComponentValidationResult result = ok();
		
		for(Entry<CRUDOperationType, Set<Pair>> ey: property.getPairs().entrySet()) {
			result = result.merge(validate(schema, ey.getKey(), ey.getValue()));
		}
		
		return result;
	}
	
	private ComponentValidationResult validate(FullSchema schema, CRUDOperationType type, Set<Pair> pairs) {
		return pairs.stream()
				.map(p -> validate(schema, type, p))
				.reduce(ok(), ComponentValidationResult::merge);
	}
	
	private ComponentValidationResult validate(FullSchema schema, CRUDOperationType type, Pair pair) {
		ComponentValidationResult result = ok();
		
		String operationName = type.name();
		String pipeName = pair.getPipeName();
		
		boolean hasPipe = schema.getPipes()
				.stream()
				.anyMatch(p -> p.getName().equals(pipeName));
		
		if(hasPipe) {
			result = result.merge(fail(
					"CRUD resource - %s".formatted(operationName),
					"Pipe name '%s' already in use."
					.formatted(pipeName)
					));
		}
		
		return result;
	}

}

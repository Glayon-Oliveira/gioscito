package com.lmlasmo.gioscito.schema.property.defaultproperty;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.schema.model.FieldType;

public interface DefaultPropertyOptionValidator {

	default ComponentValidationResult validate(DefaultPropertyOption option, FieldType fieldType) {
		if(!optionType().isInstance(option)) {
			return ComponentValidationResult.ok();
		}
		
		Set<Class<? extends FieldType>> supportedTypes = supportedTypes();
		
		if(supportedTypes.isEmpty()) return ComponentValidationResult.ok();
		
		boolean isSupported = supportedTypes.stream()
				.anyMatch(f -> f.isInstance(fieldType));
		
		if(isSupported) {
			return ComponentValidationResult.ok();
		}
		
		ComponentValidationError error = new ComponentValidationError(
				option.getName(),
				"It does not supports " + fieldType.getName()
				);
		
		return ComponentValidationResult.fail(error);
	}
	
	Class<? extends DefaultPropertyOption> optionType();
	
	Set<Class<? extends FieldType>> supportedTypes();
	
}

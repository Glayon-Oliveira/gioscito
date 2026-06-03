package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

public interface PropertyContentValidatorFactory extends FieldContentFactory<FieldPropertyContentValidator>,
	ContentInnerSupport {
	
	public boolean supports(FieldProperty property);
	
	@Override
	public default boolean supports(FieldScheme fieldScheme) {
		return fieldScheme.getProperties()
				.stream()
				.anyMatch(this::supports);
	}
	
}

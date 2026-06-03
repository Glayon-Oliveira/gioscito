package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

public interface PropertyContentTransformerFactory extends FieldContentFactory<FieldPropertyContentTransformer>,
	ContentInnerSupport {

	public boolean supports(FieldProperty property);
	
	@Override
	public default boolean supports(FieldScheme fieldScheme) {
		return fieldScheme.getProperties()
				.stream()
				.anyMatch(this::supports);
	}
	
}

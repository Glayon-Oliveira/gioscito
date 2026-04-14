package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;

public interface FieldContentParserFactory extends FieldContentFactory<FieldContentParser> {

	public boolean supports(FieldType type);
	
	@Override
	public default boolean supports(FieldScheme fieldScheme) {
		return supports(fieldScheme.getType());
	}
	
}

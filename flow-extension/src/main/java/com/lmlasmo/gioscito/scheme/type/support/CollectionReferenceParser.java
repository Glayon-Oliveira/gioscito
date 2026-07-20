package com.lmlasmo.gioscito.scheme.type.support;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType;

public class CollectionReferenceParser implements FieldTypeParser {

	@Override
	public boolean matcher(String key) {
		return key.startsWith("collection:");
	}

	@Override
	public FieldTypeParserResult<? extends FieldType> parse(Object value) {
		String collectionName = value.toString().replaceFirst("collection:", "");
		
		return new FieldTypeParserResult<>(new CollectionReferenceType(collectionName));
	}
	
}
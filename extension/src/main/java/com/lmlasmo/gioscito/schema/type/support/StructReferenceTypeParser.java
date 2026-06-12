package com.lmlasmo.gioscito.schema.type.support;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.StructReferenceType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

public class StructReferenceTypeParser implements FieldTypeParser {
	
	@Override
	public boolean matcher(String key) {
		return key.startsWith("struct:");
	}

	@Override
	public FieldTypeParserResult<? extends FieldType> parse(Object value) {
		String structName = value.toString().replaceFirst("struct:", "").trim();
		
		if(structName.isBlank()) {
			return mountError("The struct name cannot be empty");
		}
		
		return new FieldTypeParserResult<>(new StructReferenceType(structName));
	}
	
	private FieldTypeParserResult<? extends FieldType> mountError(String message) {
		return ResultErrorHelper.mountTypeError("StructReference", message);
	}

}

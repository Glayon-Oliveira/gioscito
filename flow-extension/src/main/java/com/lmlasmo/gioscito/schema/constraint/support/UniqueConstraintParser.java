package com.lmlasmo.gioscito.schema.constraint.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.StructReferenceType;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.constraint.UniqueConstraint;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

public class UniqueConstraintParser implements FieldConstraintParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("unique");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		if(value != null) {
			return ResultErrorHelper.mountConstraintError("Unique", "It not accept value");
		}
		
		return new FieldConstraintParserResult<>(new UniqueConstraint());
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of();
	}
	
	@Override
	public Set<Class<? extends FieldType>> rejectedTypes() {
		return Set.of(
				ArrayType.class,
				StructType.class,
				StructReferenceType.class
				);
	}
	
}

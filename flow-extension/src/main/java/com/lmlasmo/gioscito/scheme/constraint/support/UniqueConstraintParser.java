package com.lmlasmo.gioscito.scheme.constraint.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructReferenceType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.constraint.UniqueConstraint;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class UniqueConstraintParser implements FieldConstraintParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("unique");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		if(value != null) {
			return ResultErrorHelper.mountConstraintError("NotNull", "It not accept value");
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
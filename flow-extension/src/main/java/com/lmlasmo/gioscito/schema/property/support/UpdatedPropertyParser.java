package com.lmlasmo.gioscito.schema.property.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldProperty;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.property.UpdatedProperty;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

public class UpdatedPropertyParser implements FieldPropertyParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("updated");
	}

	@Override
	public FieldPropertyParserResult<? extends FieldProperty> parse(Object value) {
		if(value == null) {
			return ResultErrorHelper.mountPropertyError("Updated", "Expected 'true' or 'false'");
		}
		
		boolean canUpdate = true;
		
		switch (value.toString().toLowerCase()) {
			case "false": {
				canUpdate = false;
				break;
			}
			case "true": {
				canUpdate = true;
				break;
			}
			default: {
				return ResultErrorHelper.mountPropertyError("Updated", "Expected 'true' or 'false'");
			}
		}
	
		
		return new FieldPropertyParserResult<>(new UpdatedProperty(canUpdate));
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of();
	}
	
}
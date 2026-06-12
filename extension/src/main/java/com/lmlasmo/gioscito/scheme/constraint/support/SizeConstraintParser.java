package com.lmlasmo.gioscito.scheme.constraint.support;

import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.constraint.SizeConstraint;
import com.lmlasmo.gioscito.scheme.type.StringType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class SizeConstraintParser implements FieldConstraintParser {
	
	@Override
	public boolean matcher(String key) {
		return key.equals("size");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		if(value == null) {
		    return mountError("Expected options 'min' and/or 'max'");
		}
		
		if(value instanceof Map<?,?> map) {
			if(!Set.of("min","max").containsAll(map.keySet())) {
				return mountError("Expected only the supported options: 'min' and 'max'");
			}
			
			Object min = map.get("min");
			Object max = map.get("max");
			
			try {
				Integer integerMin = (min == null)
						? null
						: Integer.parseInt(min.toString());
				
				Integer integerMax = (max == null)
						? null
						: Integer.parseInt(max.toString());
				
				if(min == null && max == null) {
				    return mountError("At least one of 'min' or 'max' must be provided");
				}
				
				if(integerMin != null && integerMin < 0) {
					return mountError("The 'min' value must be positive or zero");
				}
				
				if(integerMax != null && integerMax < integerMin) {
					return mountError("The 'max' value must be greater than or equals 'min' value");
				}
				
				return new FieldConstraintParserResult<>(new SizeConstraint(integerMin, integerMax));
			}catch(NumberFormatException e) {
				return mountError("The 'min' and 'max' values must be numbers");
			}
		}else {
			return mountError("Unsupported value type: " + value.getClass().getName());
		}
	}
	
	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(StringType.class);
	}
	
	private FieldConstraintParserResult<? extends FieldConstraint> mountError(String message) {
		return ResultErrorHelper.mountConstraintError("Size", message);
	}

}

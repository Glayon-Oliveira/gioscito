package com.lmlasmo.gioscito.schema.constraint.support;

import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import com.lmlasmo.gioscito.core.schema.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.constraint.RegexConstraint;
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

public class RegexConstraintParser implements FieldConstraintParser {
	
	@Override
	public boolean matcher(String key) {
		return key.equals("regex");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		if(value == null) { 
			return mountError(
					"Expected a regex string or the supported options: 'value' and 'message' (optional)"
					);
		}

		if(value instanceof Map<?, ?> map) {
			Object regexValue = map.get("value");
			Object message = map.get("message");
			
			if(regexValue == null) {
				return mountError("The option 'value' was expected");
			}
			
			if(!Set.of("value","message").containsAll(map.keySet())) {
				return mountError("Expected only the supported options: 'value' and 'message'");
			}
			
			return extractRegex(
					regexValue.toString(), 
					message != null ? message.toString() : null
					);
		}else {
			return extractRegex(value.toString(), null);
		}
	}
	
	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(StringType.class);
	}
	
	private FieldConstraintParserResult<? extends FieldConstraint> mountError(String message) {
		return ResultErrorHelper.mountConstraintError("Regex",message);
	}
	
	private FieldConstraintParserResult<RegexConstraint> extractRegex(String value, String defaultMessage) {
		try {
			Pattern pattern = Pattern.compile(value);
			
			return new FieldConstraintParserResult<>(new RegexConstraint(pattern, defaultMessage));
		}catch(PatternSyntaxException e) {
			ComponentParserError error = new ComponentParserError(
					"regex",
					e.getMessage()
					);
			
			return new FieldConstraintParserResult<>(error);
		}
	}

}

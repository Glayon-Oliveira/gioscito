package com.lmlasmo.gioscito.schema.constraint;

import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RegexConstraintSupport {
	
	public static class ConstraintParser implements FieldConstraintParser {
	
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
	
	
	
	public static class ValidatorFactory implements ConstraintContentValidatorFactory {
		
		@Override
		public FieldConstraintContentValidator create(FieldSchema fieldSchema) {
			String fieldName = fieldSchema.getName();
			
			RegexConstraint regex = ExtractHelper.extractConstraint(fieldSchema, RegexConstraint.class)
					.get();
			
			String message = (regex.getMessage() != null)
					? regex.getMessage()
					: "Value does not match the required pattern";
			
			return value -> {
				if(value == null) return FieldValidationResult.ok();
				
				if(regex.getPattern().matcher(value.toString()).matches()) {
					return FieldValidationResult.ok();
				}
				
				FieldValidationError error = new FieldValidationError(fieldName, message);
				
				return FieldValidationResult.fail(error);
			};
		}

		@Override
		public boolean supports(FieldConstraint constraint) {
			return constraint instanceof RegexConstraint;
		}
		
	}


}

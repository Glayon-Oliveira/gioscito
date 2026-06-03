package com.lmlasmo.gioscito.schema.constraint;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NotBlankConstraintSupport {
	
	public static class ConstraintParser implements FieldConstraintParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("not_blank");
		}

		@Override
		public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
			boolean active = true;
			
			if(value != null) {
				if(value instanceof Boolean bool) {
					active = bool;
				}else {
					return ResultErrorHelper.mountConstraintError("Not Blank", "Expected a boolean value or null. Default: true)");
				}
			}
			
			return new FieldConstraintParserResult<>(new NotBlankConstraint(active));
		}

		@Override
		public Set<Class<? extends FieldType>> supportedTypes() {
			return Set.of(StringType.class);
		}
		
	}
	
	
	
	public static class ValidatorFactory implements ConstraintContentValidatorFactory {

		@Override
		public FieldConstraintContentValidator create(FieldSchema fieldSchema) {
			String name = fieldSchema.getName();
			
			return value -> {
				if(value == null) return FieldValidationResult.ok();
				
				if(!value.toString().isBlank()) {
					return FieldValidationResult.ok();
				}
				
				return FieldValidationResult.fail(
						new FieldValidationError(name, "Value cannot be blank")
						);
			};
		}

		@Override
		public boolean supports(FieldConstraint constraint) {
			return constraint instanceof NotBlankConstraint notblank && notblank.isActive();
		}
		
	}

}

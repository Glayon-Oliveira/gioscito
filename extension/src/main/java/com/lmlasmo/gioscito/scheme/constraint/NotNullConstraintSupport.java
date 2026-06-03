package com.lmlasmo.gioscito.scheme.constraint;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NotNullConstraintSupport {
	
	public static class ConstraintParser implements FieldConstraintParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("not_null");
		}

		@Override
		public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
			boolean active = true;
			
			if(value != null) {
				if(value instanceof Boolean bool) {
					active = bool;
				}else {
					return ResultErrorHelper.mountConstraintError("Not Null", "Expected a boolean value or null. Default: true)");
				}
			}
			
			return new FieldConstraintParserResult<>(new NotNullConstraint(active));
		}

		@Override
		public Set<Class<? extends FieldType>> supportedTypes() {
			return Set.of();
		}

	}
	
	
	
	public static class ValidatorFactory implements ConstraintContentValidatorFactory {

		@Override
		public FieldConstraintContentValidator create(FieldScheme fieldScheme) {
			String name = fieldScheme.getName();
			
			return value -> {
				if(value == null) {
					return FieldValidationResult.fail(new FieldValidationError(name, "Value must be not null"));
				}
				
				return FieldValidationResult.ok();
			};
		}

		@Override
		public boolean supports(FieldConstraint constraint) {
			return constraint instanceof NotNullConstraint notnull && notnull.isActive();
		}
		
		@Override
		public Set<ContentInnerOption> innerOptions() {
			return Set.of(
					ContentInnerOption.ON_INNER,
					ContentInnerOption.ON_ARRAY,
					ContentInnerOption.ON_STRUCT
					);
		}

	}

}
package com.lmlasmo.gioscito.scheme.constraint;

import java.time.Instant;
import java.time.temporal.Temporal;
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
import com.lmlasmo.gioscito.scheme.type.DateTimeType;
import com.lmlasmo.gioscito.scheme.type.DateType;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FutureConstraintSupport {
	
	public static class ConstraintParser implements FieldConstraintParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("future");
		}

		@Override
		public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
			if(value == null) {
				return new FieldConstraintParserResult<>(new FutureConstraint());
			}
			
			String strValue = value.toString();
			
			return TemporalConstraintHelper.parse(strValue, "Future", t -> new FutureConstraint(t));
		}

		@Override
		public Set<Class<? extends FieldType>> supportedTypes() {
			return Set.of(
					DateType.class,
					DateTimeType.class
					);
		}

	}
	
	
	
	public static class ValidatorFactory implements ConstraintContentValidatorFactory {

		@Override
		public FieldConstraintContentValidator create(FieldScheme fieldScheme) {
			String fieldName = fieldScheme.getName();
			FutureConstraint future = ExtractHelper.extractConstraint(fieldScheme, FutureConstraint.class)
					.get();
			
			Temporal temporal = future.getValue(); 
			
			return value -> {
				if(value == null) return FieldValidationResult.ok();
				
				boolean isFuture = true;
				
				if(value instanceof Temporal temp) {
					Instant instantValue = TemporalConstraintHelper.normalizeToInstant(temp);
					Instant reference = TemporalConstraintHelper.normalizeToInstant(temporal); 
					
					isFuture = isAfter(instantValue, reference);
				}
				
				if(isFuture) {
					return FieldValidationResult.ok();
				}else {
					FieldValidationError error = new FieldValidationError(
							fieldName,
							"The value must be in the future"
							);
					
					return FieldValidationResult.fail(error);
				}
			};
		}

		@Override
		public boolean supports(FieldConstraint constraint) {
			return constraint instanceof FutureConstraint;
		}
		
		private boolean isAfter(Instant timestamp, Instant reference) {
			return timestamp.isAfter(reference);
		}
		
	}

}

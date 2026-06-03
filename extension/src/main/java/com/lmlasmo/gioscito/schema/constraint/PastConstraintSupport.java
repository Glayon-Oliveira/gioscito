package com.lmlasmo.gioscito.schema.constraint;

import java.time.Instant;
import java.time.temporal.Temporal;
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
import com.lmlasmo.gioscito.schema.type.DateTimeType;
import com.lmlasmo.gioscito.schema.type.DateType;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PastConstraintSupport {
	
	public static class ConstraintParser implements FieldConstraintParser {
	
		@Override
		public boolean matcher(String key) {
			return key.equals("past");
		}

		@Override
		public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
			if(value == null) {
				return new FieldConstraintParserResult<>(new PastConstraint());
			}
			
			String strValue = value.toString();
			
			return TemporalConstraintHelper.parse(strValue, "Past", t -> new PastConstraint(t));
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
		public FieldConstraintContentValidator create(FieldSchema fieldSchema) {
			String fieldName = fieldSchema.getName();
			
			PastConstraint past = ExtractHelper.extractConstraint(fieldSchema, PastConstraint.class)
					.get();
			
			Temporal temporal = past.getValue();
			
			return value -> {
				if(value == null) return FieldValidationResult.ok();
				
				boolean isPast = true;
				
				if(value instanceof Temporal temp) {
					Instant timestamp = TemporalConstraintHelper.normalizeToInstant(temp);
					Instant reference = TemporalConstraintHelper.normalizeToInstant(temporal);
					
					isPast = isBefore(timestamp, reference);
				}
				
				if(isPast) {
					return FieldValidationResult.ok();
				}else {
					FieldValidationError error = new FieldValidationError(
							fieldName,
							"The value must be a past date time"
							);
					
					return FieldValidationResult.fail(error);
				}
			};
		}
		
		@Override
		public boolean supports(FieldConstraint constraint) {
			return constraint instanceof PastConstraint;
		}
		
		private boolean isBefore(Instant timestamp, Instant reference) {
			return timestamp.isBefore(reference);
		}
		
	}

}

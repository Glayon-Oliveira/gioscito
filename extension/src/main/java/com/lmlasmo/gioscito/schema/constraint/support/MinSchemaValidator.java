package com.lmlasmo.gioscito.schema.constraint.support;

import static com.lmlasmo.gioscito.schema.constraint.support.NumberConstraintHelper.toBigDecimal;

import java.math.BigDecimal;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaValidator;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.schema.constraint.MaxConstraint;
import com.lmlasmo.gioscito.schema.constraint.MinConstraint;

public class MinSchemaValidator implements FieldSchemaValidator {

		@Override
		public ComponentValidationResult validate(FullSchema schema) {
			ComponentValidationResult result = schema.getCollections()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.map(f -> validate(schema, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			if(result.isFailure()) return result;
			
			result = schema.getStructs()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.map(f -> validate(schema, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			return result;
		}

		@Override
		public ComponentValidationResult validate(FullSchema schema, FieldSchema fieldSchema) {
			MaxConstraint maxConstraint = fieldSchema.getConstraints()
					.stream()
					.filter(MaxConstraint.class::isInstance)
					.map(MaxConstraint.class::cast)
					.findFirst()
					.orElse(null);
			
			MinConstraint minConstraint = fieldSchema.getConstraints()
					.stream()
					.filter(MinConstraint.class::isInstance)
					.map(MinConstraint.class::cast)
					.findFirst()
					.orElse(null);
			
			if(minConstraint == null || maxConstraint == null) return ComponentValidationResult.ok();
			
			BigDecimal maxConstraintValue = toBigDecimal(maxConstraint.getValue()); 
			BigDecimal minConstraintValue = toBigDecimal(minConstraint.getValue());
			
			if(minConstraintValue.compareTo(maxConstraintValue) > 0) {
				ComponentValidationError error = new ComponentValidationError(
						"'%s' field: Min".formatted(fieldSchema.getName()),
						"The min value must be less or equal than max, but: %s > %s".formatted(minConstraintValue, maxConstraintValue)
						);
				
				return ComponentValidationResult.fail(error);
			}
			
			return ComponentValidationResult.ok();
		}
	
}

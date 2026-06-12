package com.lmlasmo.gioscito.scheme.constraint.support;

import static com.lmlasmo.gioscito.scheme.constraint.support.NumberConstraintHelper.toBigDecimal;

import java.math.BigDecimal;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.scheme.constraint.MaxConstraint;
import com.lmlasmo.gioscito.scheme.constraint.MinConstraint;

public class MinSchemeValidator implements FieldSchemeValidator {

		@Override
		public ComponentValidationResult validate(FullScheme scheme) {
			ComponentValidationResult result = scheme.getCollections()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.map(f -> validate(scheme, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			if(result.isFailure()) return result;
			
			result = scheme.getStructs()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.map(f -> validate(scheme, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			return result;
		}

		@Override
		public ComponentValidationResult validate(FullScheme scheme, FieldScheme fieldScheme) {
			MaxConstraint maxConstraint = fieldScheme.getConstraints()
					.stream()
					.filter(MaxConstraint.class::isInstance)
					.map(MaxConstraint.class::cast)
					.findFirst()
					.orElse(null);
			
			MinConstraint minConstraint = fieldScheme.getConstraints()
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
						"'%s' field: Min".formatted(fieldScheme.getName()),
						"The min value must be less or equal than max, but: %s > %s".formatted(minConstraintValue, maxConstraintValue)
						);
				
				return ComponentValidationResult.fail(error);
			}
			
			return ComponentValidationResult.ok();
		}
	
}

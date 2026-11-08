package com.lmlasmo.gioscito.core.flow.content;

import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;

public interface FieldConstraintContentValidator {

	public FieldValidationResult validate(Object value);
	
	public default FieldValidationResult validate(SetterElement setter) {
		if(setter instanceof ValueSetterElement<?> valueSetter) {
			return validate(valueSetter.getValue());
		}
		
		return FieldValidationResult.ok();
	}
	
}

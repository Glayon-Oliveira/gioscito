package com.lmlasmo.gioscito.core.flow.data.validation;

import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;

public interface FieldDataValidator {

	public ReactiveSingler<DataValidationResult> validate(ReactiveSingler<Object> singler);
	
}

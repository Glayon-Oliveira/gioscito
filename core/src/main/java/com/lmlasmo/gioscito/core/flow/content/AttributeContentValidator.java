package com.lmlasmo.gioscito.core.flow.content;

import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;

public interface AttributeContentValidator {

	AttributeValidationResult validate(Content content);
	
	AttributeValidationResult validate(UpdateContent content);
	
}

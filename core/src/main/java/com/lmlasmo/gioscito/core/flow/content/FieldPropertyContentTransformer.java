package com.lmlasmo.gioscito.core.flow.content;

import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;

public interface FieldPropertyContentTransformer {

	public Object transform(Object value);
	
	@SuppressWarnings("unchecked")
	public default SetterElement transform(SetterElement setter) {
		if(setter instanceof ValueSetterElement<?>) {
			ValueSetterElement<Object> valueSetter = (ValueSetterElement<Object>) setter;
			valueSetter.setValue(transform(valueSetter.getValue()));
		}
		
		return setter;
	}
	
}

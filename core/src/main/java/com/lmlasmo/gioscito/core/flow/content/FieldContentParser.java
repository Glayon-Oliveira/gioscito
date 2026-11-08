package com.lmlasmo.gioscito.core.flow.content;

import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;

public interface FieldContentParser {

	public ParserResult parse(Object value);
	
	@SuppressWarnings("unchecked")
	public default ParserResult parse(SetterElement setter) {
		if(setter instanceof ValueSetterElement<?>) {
			ValueSetterElement<Object> valueSetter = (ValueSetterElement<Object>) setter;
			ParserResult result = parse(valueSetter.getValue());
			
			if(result.isSucessful()) {
				valueSetter.setValue(result.getValue());
				return ParserResult.ok(valueSetter);
			}
			
			return result;
		}
		
		return ParserResult.ok(setter);
	}
	
}

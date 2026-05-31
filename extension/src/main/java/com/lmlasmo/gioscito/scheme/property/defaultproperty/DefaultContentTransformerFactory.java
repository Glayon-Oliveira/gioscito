package com.lmlasmo.gioscito.scheme.property.defaultproperty;

import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.util.PreValidator;

public class DefaultContentTransformerFactory implements PropertyContentTransformerFactory {

	@Override
	public FieldPropertyContentTransformer create(FieldScheme fieldScheme) {
		DefaultProperty defaultProperty = fieldScheme.getProperties()
				.stream()
				.filter(DefaultProperty.class::isInstance)
				.map(DefaultProperty.class::cast)
				.findFirst()
				.orElseThrow();
		
		UnaryOperator<Object> defaultValue = defaultProperty.getOption().
				resolveDefault(fieldScheme);
		
		return defaultValue::apply;
	}

	@Override
	public boolean supports(FieldProperty property) {
		if(property instanceof DefaultProperty defaultProperty) {
			return !defaultProperty.isPreValidation();
		}
		
		return false;
	}
	
	@PreValidator
	public static class PreValidationTransformer extends DefaultContentTransformerFactory {
		
		@Override
		public boolean supports(FieldProperty property) {
			if(property instanceof DefaultProperty defaultProperty) {
				return defaultProperty.isPreValidation();
			}
			
			return false;
		}
		
	}

}

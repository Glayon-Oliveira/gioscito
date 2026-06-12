package com.lmlasmo.gioscito.schema.property.support;

import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.schema.model.FieldProperty;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.util.PreValidator;
import com.lmlasmo.gioscito.schema.property.DefaultProperty;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

public class DefaultContentTransformerFactory implements PropertyContentTransformerFactory {

	@Override
	public FieldPropertyContentTransformer create(FieldSchema fieldSchema) {
		DefaultProperty defaultProperty = fieldSchema.getProperties()
				.stream()
				.filter(DefaultProperty.class::isInstance)
				.map(DefaultProperty.class::cast)
				.findFirst()
				.orElseThrow();
		
		UnaryOperator<Object> defaultValue = defaultProperty.getOption().
				resolveDefault(fieldSchema);
		
		if(defaultProperty.isPreValidation()) {
			return new PreValidationTransformer(defaultValue);
		}
		
		return defaultValue::apply;
	}

	@Override
	public boolean supports(FieldProperty property) {
		return property instanceof DefaultProperty;
	}
	
	@PreValidator
	@RequiredArgsConstructor
	public static class PreValidationTransformer implements FieldPropertyContentTransformer {

		@NonNull private UnaryOperator<Object> defaultValue;
		
		@Override
		public Object transform(Object value) {
			return defaultValue.apply(value);
		}
		
	}

}

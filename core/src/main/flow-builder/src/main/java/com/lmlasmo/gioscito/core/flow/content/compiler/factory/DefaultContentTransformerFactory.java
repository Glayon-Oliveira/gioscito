package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.schema.DefaultProperty;
import com.lmlasmo.gioscito.core.schema.DefaultPropertyOption;
import com.lmlasmo.gioscito.core.schema.FieldSchema;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class DefaultContentTransformerFactory {

	static DefaultProperty extractDefaultProperty(FieldSchema field) {
		return field.getProperties()
				.stream()
				.filter(DefaultProperty.class::isInstance)
				.map(DefaultProperty.class::cast)
				.findFirst()
				.orElse(null);
	}
	
	static DefaultPropertyOption extractDefaultPropertyOption(FieldSchema field) {
		DefaultProperty property = extractDefaultProperty(field);
		
		if(property != null) {
			return property.getOption();
		}
		
		return null;
	}
	
	public static boolean supports(FieldSchema field) {
		return extractDefaultProperty(field) != null;
	}
	
	public static FieldPropertyContentTransformer create(FieldSchema field, PropertyContentTransformerFactory factory) {
		DefaultPropertyOption option = DefaultContentTransformerFactory.extractDefaultPropertyOption(field);
		
		FieldPropertyContentTransformer transformer = (factory != null)
				? factory.create(field)
				: null;
		
		if(option == null) {
			return transformer;
		}
		
		UnaryOperator<Object> operator = option.resolveDefault(field);
		
		return value -> {
			if(value == null) {
				return operator.apply(value);
			}else if(value instanceof ValueSetterElement setter && setter.isNull()) {
				return new ValueSetterElement<>(operator.apply(setter.getValue()));
			}
			
			return (transformer != null)
					? transformer.transform(value)
					: value;
		};
	}
	
}

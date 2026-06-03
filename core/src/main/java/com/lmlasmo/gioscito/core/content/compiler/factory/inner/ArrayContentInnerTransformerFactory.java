package com.lmlasmo.gioscito.core.content.compiler.factory.inner;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.lmlasmo.gioscito.core.content.CollectionContentTransformerException;
import com.lmlasmo.gioscito.core.content.compiler.factory.ContentInnerSupport.ContentInnerOption;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayContentInnerTransformerFactory {

	public static FieldPropertyContentTransformer create(FieldScheme field, PropertyContentTransformerFactory factory) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldPropertyContentTransformer selfTransformer = null;
			
			if(factory.containsOption(ContentInnerOption.ON_ARRAY) && factory.supports(field)) {
				selfTransformer = factory.create(field);
			}
			
			FieldScheme innerField = new FieldScheme(
					field.getName(),
					subType,
					field.getProperties(),
					field.getConstraints()
					);
			
			FieldPropertyContentTransformer transformer = FieldContentInnerFactory.create(innerField, factory);
			
			if(transformer == null && selfTransformer == null) {
				return null;
			}else if(transformer == null) {
				return selfTransformer;
			}
			
			return new ArrayContentInnerTransformer(field.getName(), transformer, selfTransformer);
		}
		
		throw new IllegalArgumentException("The field must has array type");
	}

	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class ArrayContentInnerTransformer implements FieldPropertyContentTransformer {
		
		@NonNull private String fieldName;
		@NonNull private FieldPropertyContentTransformer transformer;
		private FieldPropertyContentTransformer selfTransformer;

		@Override
		public Object transform(Object value) {
			List<Object> arrayValues = new ArrayList<>();
			
			if(selfTransformer != null) {
				value = selfTransformer.transform(value);
			}
			
			if(value instanceof Collection<?> array) {
				Object self = array;
				
				if(self instanceof Collection<?> selfArray) {
					for(Object item: selfArray) {
						try {
							arrayValues.add(transformer.transform(item));
						}catch(Exception e) {
							throw new CollectionContentTransformerException("Failure in transforming the values of the '" + fieldName + "' field", e);
						}
					}
				}
			}
						
			return arrayValues;
		}
		
	}
	
}

package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.lmlasmo.gioscito.core.content.CollectionContentTransformerException;
import com.lmlasmo.gioscito.core.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayContentTransformerFactory {

	public static FieldPropertyContentTransformer create(FieldSchema field, PropertyContentTransformerFactory factory) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldSchema nestedField = new FieldSchema(
					arrayType.getName(),
					subType,
					field.getProperties(),
					field.getConstraints()
					);
			
			FieldPropertyContentTransformer transformer = FieldContentDispatcher.dispatch(nestedField, factory);
			
			if(transformer == null) return null;
			
			return new ArrayContentTransformer(field.getName(), transformer);
		}
		
		throw new IllegalArgumentException("The field must has array type");
	}

	@RequiredArgsConstructor
	public static class ArrayContentTransformer implements FieldPropertyContentTransformer {
		
		@NonNull private String fieldName;
		@NonNull private FieldPropertyContentTransformer transformer;

		@Override
		public Object transform(Object value) {
			List<Object> arrayValues = new ArrayList<>();
			
			if(value instanceof Collection<?> array) {
				for(Object item: array) {
					try {
						arrayValues.add(transformer.transform(item));
					}catch(Exception e) {
						throw new CollectionContentTransformerException("Failure in transforming the values of the '" + fieldName + "' field", e);
					}
				}
			}
						
			return arrayValues;
		}
		
	}
	
}

package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.lmlasmo.gioscito.core.flow.content.CollectionContentTransformerException;
import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.NestedContentSupport.NestedContentOption;
import com.lmlasmo.gioscito.core.flow.content.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.PrimarySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SuperSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayContentTransformerFactory {

	public static FieldPropertyContentTransformer create(FieldSchema field, PropertyContentTransformerFactory factory) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldPropertyContentTransformer selfTransformer = null;
			
			if(factory.containsOption(NestedContentOption.ON_ARRAY) && factory.supports(field)) {
				selfTransformer = factory.create(field);
			}
			
			FieldSchema nestedField = new FieldSchema(
					field.getName(),
					subType,
					field.getProperties(),
					field.getConstraints()
					);
			
			FieldPropertyContentTransformer transformer = FieldContentDispatcher.dispatch(nestedField, factory);
			
			if(transformer == null && selfTransformer == null) {
				return null;
			}else if(transformer == null) {
				return selfTransformer;
			}
			
			return new ArrayContentTransformer(field.getName(), transformer, selfTransformer);
		}
		
		throw new IllegalArgumentException("The field must has array type");
	}

	@ToString
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class ArrayContentTransformer implements FieldPropertyContentTransformer {
		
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
		
		@Override
		public SetterElement transform(SetterElement setter) {
			if(selfTransformer != null
				&& (setter instanceof ArraySetterElement
					|| setter instanceof SuperSetterElement
					|| setter instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull())) {
				
				setter = selfTransformer.transform(setter);
			}
			
			if(setter instanceof ArraySetterElement arraySetter) {
				ArraySetterElement arrayValues = new ArraySetterElement();
				
				for(PrimarySetterElement item: arraySetter) {
					try {
						arrayValues.add((PrimarySetterElement) transformer.transform(item));
					}catch(Exception e) {
						throw new CollectionContentTransformerException("Failure in transforming the values of the '" + fieldName + "' field", e);
					}
				}
				
				return arrayValues;
			}else if(setter instanceof IndexSetterElement indexSetter) {
				SetterElement element = null;
				
				try {
					element = transformer.transform(indexSetter.getSubElement());
				}catch(Exception e) {
					throw new CollectionContentTransformerException("Failure in transforming the values of the '" + fieldName + "' field", e);
				}
				
				return new IndexSetterElement(
						indexSetter.getIndex(),
						(PrimarySetterElement) element);
			}else if(setter instanceof AppendSetterElement appendSetter) {
				SetterElement element = null;
				
				try {
					element = transformer.transform(appendSetter.getSubElement());
				}catch(Exception e) {
					throw new CollectionContentTransformerException("Failure in transforming the values of the '" + fieldName + "' field", e);
				}
				
				return new AppendSetterElement((PrimarySetterElement) element);
			}
						
			return setter;
		}
		
	}
	
}

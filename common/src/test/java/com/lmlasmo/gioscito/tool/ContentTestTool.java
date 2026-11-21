package com.lmlasmo.gioscito.tool;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.flow.content.compiler.ContentProcessorGenerator;
import com.lmlasmo.gioscito.core.flow.content.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.PrimarySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.StructType;

import lombok.Getter;

@Getter
public final class ContentTestTool {
	
	public static ContentProcessorGenerator generator() {
		return new ContentProcessorGenerator(ContextTestTool.CONTEXT);
	}
	
	public static Map<String, Object> buildContent(CollectionSchema collection, Class<? extends FieldType> targetType,
			Function<FieldSchema, Object> valueProvider) {

		Map<String, Object> content = new HashMap<>();

		for (FieldSchema field : collection.getFields()) {
			Object value = resolveValue(field, field.getType(), targetType, valueProvider);
			
			if(valueProvider.apply(field) != null && value == null) {
				continue;
			}
			
			content.put(field.getName(), value);
		}

		return content;
	}
	
	private static Object resolveValue(FieldSchema field, FieldType currentType, Class<? extends FieldType> targetType,
			Function<FieldSchema, Object> valueProvider) {

		if (targetType.isInstance(currentType)) {
			return valueProvider.apply(field);
		}

		if (currentType instanceof ArrayType arrayType) {
			Object subValue = resolveValue(field, arrayType.getSubType(), targetType, valueProvider);

			if (subValue != null) {
				return List.of(subValue);
			}
			
			return null;
		}

		if (currentType instanceof StructType structType) {
			Map<String, Object> struct = new HashMap<>();

			for (FieldSchema subField : structType.getStructSchema().getFields()) {
				Object subValue = resolveValue(subField, subField.getType(), targetType, valueProvider);

				if (subValue != null) {
					struct.put(subField.getName(), subValue);
				}
			}

			return struct.isEmpty() ? Map.of() : struct;
		}
		
		return null;
	}
	
	public static UpdateContent buildSetterUpdate(CollectionSchema collection, Class<? extends FieldType> targetType,
			Function<FieldSchema, Object> valueProvider) {

		return buildSetterUpdate(collection, targetType, null, false, valueProvider);
	}
	
	public static UpdateContent buildSetterUpdate(CollectionSchema collection, Class<? extends FieldType> targetType,
			int index, Function<FieldSchema, Object> valueProvider) {

		return buildSetterUpdate(collection, targetType, index, false, valueProvider);
	}
	
	public static UpdateContent buildSetterUpdate(CollectionSchema collection, Class<? extends FieldType> targetType,
			boolean append, Function<FieldSchema, Object> valueProvider) {

		return buildSetterUpdate(collection, targetType, null, append, valueProvider);
	}
	
	private static UpdateContent buildSetterUpdate(CollectionSchema collection, Class<? extends FieldType> targetType,
			Integer index, boolean append, Function<FieldSchema, Object> valueProvider) {

		UpdateContent update = new UpdateContent();
		
		for (FieldSchema field : collection.getFields()) {
			SetterElement element = resolveSetterValue(field, field.getType(), targetType, index, append, valueProvider);
			
			if(element != null) {
				update.getSetter().put(field.getName(), element);
			}
			
		}

		return update;
	}
	
	private static SetterElement resolveSetterValue(FieldSchema field, FieldType currentType, Class<? extends FieldType> targetType,
			Integer index, boolean append, Function<FieldSchema, Object> valueProvider) {
		
		if (targetType.isInstance(currentType) && !(field.getType() instanceof StructType)) {
			return new ValueSetterElement<>(valueProvider.apply(field));
		}

		if (currentType instanceof ArrayType arrayType) {
			SetterElement element = resolveSetterValue(field, arrayType.getSubType(), targetType, index, append, valueProvider);
			
			if(element instanceof PrimarySetterElement primarySetter) {
				if(index != null) {
					return new IndexSetterElement(0, primarySetter);
				}else if(append) {
					return new AppendSetterElement(primarySetter);
				}else {
					return new ArraySetterElement(List.of(primarySetter));
				}
			}

			return null;
		}

		if (currentType instanceof StructType structType) {
			MapSetterElement mapSetter = new MapSetterElement();
			
			boolean empty = true;

			for (FieldSchema subField : structType.getStructSchema().getFields()) {
				SetterElement element = resolveSetterValue(subField, subField.getType(), targetType, index, append, valueProvider);

				if (element != null) {
					mapSetter.put(subField.getName(), element);
					empty = false;
				}
			}

			return !empty ? mapSetter : null;
		}
		
		return null;
	}
	
}

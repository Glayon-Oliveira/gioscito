package com.lmlasmo.gioscito.tool;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.flow.content.compiler.CollectionContentProcessorGenerator;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.StructType;

import lombok.Getter;

@Getter
public final class ContentTestTool {
	
	public static CollectionContentProcessorGenerator generator() {
		return new CollectionContentProcessorGenerator(ContextTestTool.CONTEXT);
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
	
}

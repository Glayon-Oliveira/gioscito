package com.lmlasmo.gioscito.core.flow.content;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.CollectionReservedFieldNames;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.core.schema.SystemField;

import lombok.Getter;
import lombok.NonNull;

public class UnknownFieldVerifier {
	
	private Set<String> fieldKeys;
	@Getter private Set<String> systemFieldKeys;
	
	public UnknownFieldVerifier(@NonNull StructSchema struct, @NonNull Set<String> ignoredFields, @NonNull Set<SystemField> systemFields) {
		this.fieldKeys = extractPaths(struct.getFields(), ignoredFields);
		
		this.systemFieldKeys = Stream.concat(
				new CollectionReservedFieldNames().stream(),
				systemFields.stream()
				)
				.map(SystemField::getName)
				.collect(Collectors.toSet());
	}
	
	public void verify(Set<String> keys) {
		verify(keys, false);
	}
	
	public void verify(Set<String> keys, boolean allowSystemKeys) {
		Set<String> rejectKeys = new HashSet<>();
		
		for(String key: keys) {
			if(!(fieldKeys.contains(key) || (allowSystemKeys && systemFieldKeys.contains(key)))) {
				rejectKeys.add(key);
			}
		}
		
		if(!rejectKeys.isEmpty()) {
			throw new UnknownFieldsException(rejectKeys);
		}
	}
	
	public static Set<String> extractPaths(Content content) {
		Set<String> keys = new HashSet<>();
		
		for(Entry<String,Object> ey: content) {
			keys.add(ey.getKey());
			
			extractPathsFromValue(ey.getValue())
			.stream()
			.map(s -> String.join(".", ey.getKey(), s))
			.forEach(keys::add);
		}
		
		return keys;
	}
	
	@SuppressWarnings("unchecked")
	private static Set<String> extractPathsFromValue(Object value) {
		Set<String> keys = new HashSet<>();
		
		if(value instanceof Map<?,?> map) {
			Content content = new Content((Map<String, Object>) map);
			
			keys.addAll(extractPaths(content));
		}else if(value instanceof Collection<?> array) {
			for(Object v: array) {
				keys.addAll(extractPathsFromValue(v));
			}
		}
		
		return keys;
	}
	
	public static Set<String> extractPaths(Set<FieldSchema> fields) {
		return extractPaths(fields, Set.of());
	}
	
	public static Set<String> extractPaths(Set<FieldSchema> fields, Set<String> ignoredFields) {
		return fields.stream()
				.flatMap(f -> extractPaths(f).stream())
				.filter(f -> !ignoredFields.contains(f))
				.collect(Collectors.toSet());
	}
	
	public static Set<String> extractPaths(FieldSchema field) {
		if(field.getType() instanceof StructType structType) {
			StructSchema struct = structType.getStructSchema();
			
			Set<String> keys = new HashSet<>();
			keys.add(field.getName());
			
			struct.getFields()
				.stream()
				.flatMap(f -> extractPaths(f).stream())
				.map(n -> String.join(".", field.getName(), n))
				.forEach(keys::add);
			
			return keys;
			
		}else if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			if(subType instanceof StructType structType) {
				FieldSchema fakeField = new FieldSchema(
						field.getName(),
						structType,
						field.getProperties(),
						field.getConstraints());
				
				return extractPaths(fakeField);
			}
		}
		
		return Set.of(field.getName());
	}
	
}

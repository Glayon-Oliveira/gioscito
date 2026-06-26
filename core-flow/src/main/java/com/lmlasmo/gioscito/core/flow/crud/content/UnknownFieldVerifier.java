package com.lmlasmo.gioscito.core.flow.crud.content;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.core.system.CollectionReservedFieldNames;
import com.lmlasmo.gioscito.core.system.SystemField;

import lombok.Getter;
import lombok.NonNull;

public class UnknownFieldVerifier {
	
	private Set<String> fieldKeys;
	
	@Getter private Set<String> systemFieldKeys;
	
	public UnknownFieldVerifier(@NonNull CollectionScheme collection, @NonNull Set<SystemField> systemFields) {
		this.fieldKeys = extractFieldInnerKeys(collection.getFields());
		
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
	
	public static Set<String> extractInnerKeysFromContent(Content content) {
		Set<String> keys = new HashSet<>();
		
		for(Entry<String,Object> ey: content) {
			keys.add(ey.getKey());
			
			extractInnerKeysFromValue(ey.getValue())
			.stream()
			.map(s -> String.join(".", ey.getKey(), s))
			.forEach(keys::add);
		}
		
		return keys;
	}
	
	@SuppressWarnings("unchecked")
	private static Set<String> extractInnerKeysFromValue(Object value) {
		Set<String> keys = new HashSet<>();
		
		if(value instanceof Map<?,?> map) {
			Content innerContent = new Content((Map<String, Object>) map);
			
			extractInnerKeysFromContent(innerContent).forEach(keys::add);
		}else if(value instanceof Collection<?> array) {
			for(Object v: array) {
				extractInnerKeysFromValue(v).forEach(keys::add);
			}
		}
		
		return keys;
	}
	
	public static Set<String> extractFieldInnerKeys(Set<FieldScheme> fields) {
		return fields.stream()
				.flatMap(f -> extractFieldInnerKeys(f).stream())
				.collect(Collectors.toSet());
	}
	
	public static Set<String> extractFieldInnerKeys(FieldScheme field) {
		if(field.getType() instanceof StructType structType) {
			StructScheme struct = structType.getStructScheme();
			
			Set<String> keys = new HashSet<>();
			keys.add(field.getName());
			
			struct.getFields()
				.stream()
				.flatMap(f -> extractFieldInnerKeys(f).stream())
				.map(n -> String.join(".", field.getName(), n))
				.forEach(keys::add);
			
			return keys;
			
		}else if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			if(subType instanceof StructType structType) {
				FieldScheme fakeField = new FieldScheme(
						field.getName(),
						structType,
						field.getProperties(),
						field.getConstraints());
				
				return extractFieldInnerKeys(fakeField);
			}
		}
		
		return Set.of(field.getName());
	}
	
}

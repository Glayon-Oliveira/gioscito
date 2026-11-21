package com.lmlasmo.gioscito.core.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lmlasmo.gioscito.core.flow.content.Content;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class ContentHelper {
	
	public static Object extract(Content from, List<String> fieldParts) {
		return extractValue(from, fieldParts);
	}
	
	@SuppressWarnings("unchecked")
	private static Object extractValue(Object from, List<String> fieldParts) {
		Object current = from;

		for (int cc = 0; cc<fieldParts.size(); cc++) {
			String part = fieldParts.get(cc);
			
			if(current == null) break;
			
			if(current instanceof Content c) {
				current = c.getValue(part);
			}else if(current instanceof Map<?, ?> m) {
				current = ((Map<String, Object>) m).get(part);
			}else if(current instanceof Collection<?> collection) {
				List<Object> extractedValues = new ArrayList<>();
				
				if(cc < fieldParts.size() -1) {
					current = collection;
					break;
				}
				
				List<String> subFieldParts = fieldParts.subList(cc, fieldParts.size());
				
				for(Object value: collection) {
					if(value instanceof Content content) {
						extractedValues.add(extract(content, subFieldParts));
					}else if(value instanceof Map<?,?> map) {
						extractedValues.add(extract(new Content((Map<String, Object>) map), subFieldParts));
					}else if(value instanceof Collection<?> nestedCollection) {
						extractedValues.add(extractValue(nestedCollection, subFieldParts));
					}
				}
			}
			
		}
		
		return current;
	}
	
	public static <T extends Operator<?>> Content onField(Content content, List<String> fieldParts, T operation) {
		return onField(content, new HashMap<>(content.toMap()), fieldParts, 0, operation);
	}
	
	@SuppressWarnings("unchecked")
	public static <T extends Operator<?>> Content onField(Content full, Map<String, Object> content, List<String> fieldParts, int index, T operation) {
		Map<String, Object> contentMap = content;
		
		boolean isSetter = false;
		boolean isUnsetter = operation instanceof UnsetterOperator;
		
		boolean autoCreateField = false;
		boolean autoCreateStruct = false;
		
		if(operation instanceof SetterOperator setter) {
			autoCreateField = setter.autoCreateField;
			autoCreateStruct = setter.autoCreateStruct;
			isSetter = true;
		}else if(!isUnsetter) {
			return new Content(contentMap);
		}
		
		String part = (fieldParts.size() > index)
				? fieldParts.get(index)
				: null;
		
		String cleanedPart = (part != null)
				? part.replace("[]", "")
				: null;
		
		Object value = contentMap.get(cleanedPart);
		boolean hasKey = part != null && (contentMap.containsKey(cleanedPart) || autoCreateField);
		
		if(fieldParts.size() > index+1 && value == null && !part.contains("[]") && isSetter && autoCreateStruct &&  hasKey) {
			value = new HashMap<>();
		}
		
		if(value instanceof Collection<?> collection && part != null && part.contains("[]")) {
			value = onNestedArrayField(
					full,
					new Content(content),
					collection,
					fieldParts, index,
					operation
					);
		}else if(fieldParts.size() > index && value instanceof Map<?,?> map && !part.contains("[]")) {
			value = onField(
					full,
					new HashMap<>((Map<String, Object>) map),
					fieldParts, index+1,
					operation
					).toMap();
		}else if(fieldParts.size() > index && value instanceof Content nestedContent) {
			value = onField(
					full, new HashMap<>(nestedContent.toMap()),
					fieldParts, index+1,
					operation
					).toMap();
		}else if(hasKey) {
			String path = String.join(".", fieldParts.subList(0, part != null ? index++ : index));
			
			value = (index == 0)
					? operation.apply(full, path, value)
					: operation.apply(full, new Content(content), path, value);
		}
		
		if(operation instanceof UnsetterOperator && value instanceof Boolean bool && bool) {
			contentMap.remove(cleanedPart);
		}else if(operation instanceof SetterOperator && hasKey) {
			contentMap.put(cleanedPart, value);
		}
		
		return new Content(contentMap);
	}
	
	@SuppressWarnings("unchecked")
	private static <T extends Operator<?>> Collection<?> onNestedArrayField(Content full, Content parent, Collection<?> array, List<String> fieldParts, int index, T operation) {
		List<Object> list = new ArrayList<>();
		
		boolean isSetter = operation instanceof SetterOperator;
		boolean isUnsetter = operation instanceof UnsetterOperator;
		
		if(!isSetter && !isUnsetter) {
			return array;
		}
		
		for(Object item: array) {
			if(item instanceof Map<?,?> map && fieldParts.size() > index) {
				item = onField(full, new HashMap<>((Map<String, Object>) map), fieldParts, index+1, operation)
						.toMap();
			}else if(item instanceof Content content && fieldParts.size() > index) {
				String cleanedKey = fieldParts.get(index).replace("[]", "");
				
				if(content.getKeys().contains(cleanedKey)) {
					item = onField(full, new HashMap<>(content.toMap()), fieldParts, index+1, operation);
				}
			}else {
				item = (index == 0)
						? operation.apply(full, String.join(".", fieldParts.subList(0, index+1)), item)
						: operation.apply(full, parent, String.join(".", fieldParts.subList(0, index+1)), item);
			}
			
			if(operation instanceof UnsetterOperator && item instanceof Boolean bool && bool) {
				continue;
			}
			
			list.add(item);
		}
		
		return list; 
	}	
	
	@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
	public static abstract class Operator<T> {

		@NonNull
		@Getter(value = AccessLevel.PACKAGE)
		private OperationValue<T> contentOperation;
		
		public T apply(Content full, Content parent, String path, Object v) {
			return contentOperation.apply(full, parent, path, v);
		}
		
		public T apply(Content full, String path, Object v) {
			return contentOperation.apply(full, null, path, v);
		}
		
	}
	
	public static final class SetterOperator extends Operator<Object> {
		
		@Setter private boolean autoCreateStruct = false;
		@Setter private boolean autoCreateField = false;

		public SetterOperator(OperationValue<Object> func) {
			super(func);
		}
		
		public boolean autoCreateStruct() {
			return autoCreateStruct;
		}
		
		public boolean autoCreateField() {
			return autoCreateField;
		}
		
	}	
	
	public static final class UnsetterOperator extends Operator<Boolean> {

		public UnsetterOperator(OperationValue<Boolean> func) {
			super(func);
		}
		
	}	
	
	@FunctionalInterface
	public static interface OperationValue<T> {
		
		public T apply(Content full, Content parent, String path, Object value);
		
	}

}

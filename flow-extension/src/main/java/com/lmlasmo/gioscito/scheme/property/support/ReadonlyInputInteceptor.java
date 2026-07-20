package com.lmlasmo.gioscito.scheme.property.support;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.content.PreContentProcessing;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.PrimarySetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.scheme.property.ReadonlyProperty.OnUpdateOperation;
import com.lmlasmo.gioscito.util.ContentHelper;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@PreContentProcessing
@RequiredArgsConstructor
public class ReadonlyInputInteceptor implements InputInteceptor {

	@NonNull private Map<String, OnUpdateOperation> readonlyFields;
	
	@SuppressWarnings("unchecked")
	@Override
	public <U extends ReactiveSingler<R>, R> U intecept(U singler) {
		return (U) singler.map(c -> {
			if(c instanceof Content content) {
				c = (R) processContent(content, readonlyFields.keySet());
			}else if(c instanceof UpdateContent update) {
				c = (R) processSetterUpdate(update, readonlyFields);
			}
			
			return c;
		});
	}
	
	private Content processContent(Content content, Set<String> readonlyFields) {
		for(String field: readonlyFields) {
			ContentHelper.SetterOperator setter = new ContentHelper.SetterOperator(
					(full, parent, path, value) -> {
						if(value instanceof Collection<?>) {
							return value;
						}
						
						return null;
					}
				);
			
			content = ContentHelper.onField(
					content,
					Arrays.asList(field.split("\\.")),
					setter
					);
		}
		
		return content;
	}
	
	private UpdateContent processSetterUpdate(UpdateContent update, Map<String, OnUpdateOperation> readonlyFields) {
		if(update.getSetter().isEmpty() && update.getUnsetter().isEmpty()) {
			return update;
		}
		
		Set<String> preserveFields = new LinkedHashSet<>();
		Set<String> ensureFields = new LinkedHashSet<>();
		
		readonlyFields.entrySet()
		.forEach(ey -> {
			String field = ey.getKey();
			
			switch(ey.getValue()) {
				case PRESERVE: {
					preserveFields.add(field);
					break;
				}
				case ENSURE: {
					ensureFields.add(field);
					break;
				}
			}
		});
		
		if(!preserveFields.isEmpty() && !update.getSetter().isEmpty()) {
			onPreserveOperation(update, preserveFields);
		}
		
		if(!ensureFields.isEmpty()) {
			onEnsureOperation(update, ensureFields);
		}
		
		return update;
	}
	
	private void onPreserveOperation(UpdateContent update, Set<String> preserveFields) {
		Set<String> ensureFields = new LinkedHashSet<>();
		
		update.getSetter().removeIf((f, s) -> {
			for(String field: preserveFields) {
				String cleanedField = normalize(field);
				
				if((field.contains("[]") && f.startsWith(cleanedField)) || cleanedField.startsWith(f)) {
					if(s instanceof ArraySetterElement || isInnerAppend(s)) {
						ensureFields.add(field);
					}else {
						return true;
					}
				}
			}
			
			return false;
		});
		
		if(!ensureFields.isEmpty()) {
			onEnsureOperation(update, ensureFields);
		}
	}
	
	private void onEnsureOperation(UpdateContent update, Set<String> ensureFields) {
		SetterUpdateContent setterContent = update.getSetter();
		
		Set<String> setterPaths = setterContent.keySet(true, true);
		Set<String> unsetterPaths = update.getUnsetter().keySet(true, true);
		
		Set<String> paths = Stream.concat(
				setterPaths.stream(),
				unsetterPaths.stream()
				)
				.collect(Collectors.toCollection(LinkedHashSet::new));
		
		if(paths.isEmpty()) {
			return;
		}
		
		Set<String> fields = new LinkedHashSet<>();
		Set<String> forceEnsureFields = new LinkedHashSet<>();
		
		collectEnsureFields(ensureFields, paths, fields, forceEnsureFields);
		
		for(String field: fields) {
			String cleanedField = normalize(field);
			
			boolean hasConflict = unsetterPaths.stream()
					.map(this::normalize)
					.anyMatch(cleanedField::equals);
			
			if(hasConflict) {
				continue;
			}
			
			if(cleanedField.contains(".")) {
				SetterElement target = setterContent.get(cleanedField.substring(0, cleanedField.lastIndexOf(".")));
				
				if(target instanceof MapSetterElement mapSetter && mapSetter.isEmpty()) {
					continue;
				}
			}
			
			setterContent.put(cleanedField, new ValueSetterElement<>(null));
		}
		
		for(String field: forceEnsureFields) {
			String cleanedField = normalize(field);
			
			setterContent.putIf((f, v) -> {
				if(cleanedField.startsWith(f)) {
					String subField = normalize(field.substring(field.indexOf("[]")+3));
					
					if(v.getParent() instanceof AppendSetterElement appendSetter) {
						return processAppendSetter(appendSetter, subField).getSubElement();
					}else if(v instanceof ArraySetterElement arraySetter) {
						processArraySetter(arraySetter, subField);
					}
				}
				
				return v;
			});
		}
	}
	
	private void processArraySetter(ArraySetterElement arraySetter, String subReadonlyPath) {
		for(int cc = 0; cc < arraySetter.size(); cc++) {
			SetterElement element = arraySetter.get(cc);
			
			if(element instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull()) {
				element = new MapSetterElement();
				arraySetter.set(cc, (PrimarySetterElement) element);
			}
			
			if(element instanceof MapSetterElement mapElement) {
				ensureField(mapElement, subReadonlyPath);
			}
		}
	}
	
	private AppendSetterElement processAppendSetter(AppendSetterElement appendSetter, String subReadonlyPath) {
		SetterElement subElement = appendSetter.getSubElement();
		
		if(subElement instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull()) {
			appendSetter = new AppendSetterElement(new MapSetterElement());
		}
		
		if(appendSetter.getSubElement() instanceof MapSetterElement mapSetter) {
			ensureField(mapSetter, subReadonlyPath);
		}
		
		return appendSetter;
	}
	
	private void ensureField(MapSetterElement mapSetter, String readonlyPath) {
		SetterUpdateContent setterContent = new SetterUpdateContent(mapSetter);
		
		if(!readonlyPath.contains("[]")) {
			setterContent.put(normalize(readonlyPath), new ValueSetterElement<>(null));
		}else {
			String nextArray = readonlyPath.substring(0, readonlyPath.indexOf("[]")+2);
			
			SetterElement innerElement = setterContent.get(normalize(nextArray));
			
			if(innerElement == null) {
				setterContent.put(normalize(readonlyPath), new ValueSetterElement<>(null));
			}else if(innerElement instanceof ArraySetterElement nextArraySetter) {
				String subPath = readonlyPath.substring(nextArray.length()+1);
				
				processArraySetter(nextArraySetter, subPath);
			}
		}
		
		mapSetter.putAll(setterContent);
	}
	
	private void collectEnsureFields(Set<String> ensureFields, Set<String> paths, Set<String> fields,
			Set<String> forceEnsureFields) {

		for (String field : ensureFields) {
			if (!field.contains(".") && !field.contains("[]") && !paths.contains(field)) {
				fields.add(field);
			}

			String cleanedField = normalize(field);

			for (String path : paths) {
				String cleanedPath = normalize(path);

				if (field.equals(path)) {
					fields.add(field);
					continue;
				}

				if (path.contains("[]") || path.contains("[+]")) {
					if (cleanedField.startsWith(cleanedPath)) {
						forceEnsureFields.add(field);
					}
					continue;
				}

				int lastIndex = cleanedField.lastIndexOf(".");

				if (lastIndex == -1) {
					continue;
				}

				String parent = cleanedField.substring(0, lastIndex);

				if (cleanedPath.equals(parent)
						|| cleanedPath.startsWith(parent + ".")
						|| field.startsWith(cleanedPath + ".")) {
					
					fields.add(field);
				}
			}
		}
	}
	
	private boolean isInnerAppend(SetterElement element) {
		SetterElement current = element;

	    while(current != null) {
	        if(current instanceof AppendSetterElement) {
	            return true;
	        }

	        current = current.getParent();
	    }

	    return false;
	}
	
	private String normalize(String field) {
		return field.replaceAll("\\[.*?\\]", "");
	}
	
}
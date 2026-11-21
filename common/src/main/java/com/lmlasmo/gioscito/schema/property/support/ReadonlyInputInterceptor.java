package com.lmlasmo.gioscito.schema.property.support;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.PrimarySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent.KeyOptions;
import com.lmlasmo.gioscito.core.flow.content.update.SuperSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.util.PreContentProcessing;
import com.lmlasmo.gioscito.schema.property.ReadonlyProperty.OnUpdateOperation;
import com.lmlasmo.gioscito.util.ContentHelper;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@PreContentProcessing
@RequiredArgsConstructor
public class ReadonlyInputInterceptor implements InputInterceptor {

	@NonNull private Map<String, OnUpdateOperation> readonlyFields;
	
	@SuppressWarnings("unchecked")
	@Override
	public <T extends ContentDefinition> ReactiveSingler<T> intecept(ReactiveSingler<T> singler) {
		return singler.map(c -> {
			if(c instanceof Content content) {
				c = (T) processContent(content, readonlyFields.keySet());
			}else if(c instanceof UpdateContent update) {
				c = (T) processSetterUpdate(update, readonlyFields);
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
				String cleanedField = clearField(field);
				
				if(cleanedField.equals(f)) {
					return true;
				}
				
				if(!cleanedField.startsWith(f)) {
					continue;
				}
				
				if(s instanceof ArraySetterElement || s.getParent() instanceof SuperSetterElement) {
					ensureFields.add(field);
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
		
		KeyOptions options = KeyOptions.options()
				.usePathMode()
				.allowArrayDecorator();
		
		Set<String> setterPaths = setterContent.keySet(options);
		Set<String> unsetterPaths = update.getUnsetter().keySet(options);
		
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
			String cleanedField = clearField(field);
			
			boolean hasConflict = unsetterPaths.stream()
					.map(this::clearField)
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
			String cleanedField = clearField(field);
			
			setterContent.putIf((f, v) -> {
				if(cleanedField.startsWith(f)) {
					String subField = clearField(field.substring(field.indexOf("[]")+3));
					
					if(v.getParent() instanceof SuperSetterElement spdSetter) {
						return processSuperSetter(spdSetter, subField).getSubElement();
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
	
	private SuperSetterElement processSuperSetter(SuperSetterElement spSetter, String subReadonlyPath) {
		SetterElement subElement = spSetter.getSubElement();
		
		if(subElement instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull()) {
			subElement = new MapSetterElement();
		}
		
		if(subElement instanceof MapSetterElement mapSetter) {
			ensureField(mapSetter, subReadonlyPath);
			
			if(spSetter instanceof IndexSetterElement indexSetter) {
				spSetter = new IndexSetterElement(indexSetter.getIndex(), mapSetter);
			}else {
				spSetter = new AppendSetterElement(mapSetter);
			}
		}
		
		return spSetter;
	}
	
	private void ensureField(MapSetterElement mapSetter, String readonlyPath) {
		SetterUpdateContent setterContent = new SetterUpdateContent(mapSetter);
		
		if(!readonlyPath.contains("[]")) {
			setterContent.put(clearField(readonlyPath), new ValueSetterElement<>(null));
		}else {
			String nextArray = readonlyPath.substring(0, readonlyPath.indexOf("[]")+2);
			
			SetterElement nestedElement = setterContent.get(clearField(nextArray));
			
			if(nestedElement == null) {
				setterContent.put(clearField(readonlyPath), new ValueSetterElement<>(null));
			}else if(nestedElement instanceof ArraySetterElement nextArraySetter) {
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

			String cleanedField = clearField(field);

			for(String path : paths) {
				String cleanedPath = clearField(path);

				if(field.equals(path)) {
					fields.add(field);
					continue;
				}
				
				if(Pattern.compile("\\[(\\+|\\d+)?\\]").matcher(path).find()) {
					if (cleanedField.startsWith(cleanedPath)) {
						forceEnsureFields.add(field);
					}
					continue;
				}

				int lastIndex = cleanedField.lastIndexOf(".");

				if(lastIndex == -1) {
					continue;
				}

				String parent = cleanedField.substring(0, lastIndex);

				if(cleanedPath.equals(parent)
						|| cleanedPath.startsWith(parent + ".")
						|| field.startsWith(cleanedPath + ".")) {
					
					fields.add(field);
				}
			}
		}
	}
	
	private String clearField(String field) {
		return field.replaceAll("\\[.*?\\]", "");
	}
	
}
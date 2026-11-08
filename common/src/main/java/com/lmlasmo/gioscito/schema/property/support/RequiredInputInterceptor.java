package com.lmlasmo.gioscito.schema.property.support;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexUnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.PrimarySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.SuperSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueUnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent.KeyOptions;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.util.PreContentProcessing;
import com.lmlasmo.gioscito.util.ContentHelper;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@PreContentProcessing
@RequiredArgsConstructor
public class RequiredInputInterceptor implements InputInterceptor {
	
	@NonNull private List<String> requiredFields;
	
	@SuppressWarnings("unchecked")
	@Override
	public <U extends ReactiveSingler<R>, R> U intecept(U singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return (U) singler.flatMap(c -> {
			return builder.context(ctx -> {
				CRUDOperationType operation = CRUDOperationType.valueOf(ctx.get("crudOperation").toString());
				
				if(operation == CRUDOperationType.CREATE) {
					if(c instanceof Content content) {
						return builder.build(processContent(content, requiredFields));
					}else if(c instanceof Map<?,?> map) {
						return builder.build(
								processContent(new Content((Map<String, Object>) map), requiredFields)
									.toMap()
									);
					}
				}else if(operation == CRUDOperationType.UPDATE) {
					if(c instanceof UpdateContent updateContent) {
						updateContent = processSetterUpdate(updateContent, requiredFields);
						updateContent = processUnsetterUpdate(updateContent, requiredFields);
						return builder.build(updateContent);
					}
				}
				
				return builder.build(c);
			});
		});
	}
	
	private Content processContent(Content content, List<String> requiredFields) {
		for(String field: requiredFields) {
			ContentHelper.SetterOperator setter = new ContentHelper.SetterOperator(
					(full, parent, path, value) -> value != null ? value : null
				); 
			
			setter.setAutoCreateField(true);
			setter.setAutoCreateStruct(true);
			
			content = ContentHelper.onField(
					content,
					Arrays.asList(field.split("\\.")),
					setter
					);
		}
		
		return content;
	}
	
	private UpdateContent processSetterUpdate(UpdateContent update, List<String> requiredFields) {
		SetterUpdateContent setterContent = update.getSetter();
		
		if(setterContent.isEmpty()) {
			return update;
		}
		
		Set<String> paths = setterContent.keySet(KeyOptions.options().usePathMode().allowArrayDecorator());
		
		for(String path: paths) {
			String normalizedPath = normalizeField(path);
			String cleanedPath = clearField(path);
			
			Set<String> fields = requiredFields.stream()
					.filter(f -> {
			            return f.startsWith(normalizedPath)
			            		&& !f.substring(normalizedPath.length()).startsWith("[]");
					})
					.collect(Collectors.toSet());
			
			if(fields.isEmpty()) {
				continue;
			}
			
			setterContent.compute(cleanedPath, (f, v) -> {
				SetterUpdateContent subSetterContent = new SetterUpdateContent();
				
				for(String field: fields) {
					String cleanedField = clearField(field);
					
					if(cleanedField.length() <= cleanedPath.length()) {
						continue;
					}
					
					if(v instanceof ArraySetterElement arraySetter) {
						String subPath = field.substring(normalizedPath.length()+1);
						
						processArraySetter(arraySetter, subPath);
						continue;
					}else if(v instanceof SuperSetterElement spSetter) {
						String subPath = field.substring(normalizedPath.length()+1);
						
						v = processSuperSetter(spSetter, subPath);
						continue;
					}
					
					if(v instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull()) {
						String subPath = field.substring(normalizedPath.length()+1);
						
						subPath = subPath.substring(
								0,
								Math.max(subPath.indexOf("[]")-1, subPath.length())
								);

						subSetterContent.put(subPath, new ValueSetterElement<>(null));
					}
				}
				
				if(!subSetterContent.isEmpty()) {
					MapSetterElement mapSetter = new MapSetterElement(subSetterContent);
					
					v = (v instanceof IndexSetterElement indexSetter)
							? new IndexSetterElement(indexSetter.getIndex(), mapSetter)
							: mapSetter;
				}
				
				return v;
			});
		}
		
		return update;
	}
	
	private void processArraySetter(ArraySetterElement arraySetter, String subRequiredPath) {
		for(int cc = 0; cc < arraySetter.size(); cc++) {
			SetterElement element = arraySetter.get(cc);
			
			if(element instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull()) {
				element = new MapSetterElement();
				arraySetter.set(cc, (PrimarySetterElement) element);
			}
			
			if(element instanceof MapSetterElement mapElement) {
				ensureRequiredField(mapElement, subRequiredPath);
			}
		}
	}
	
	private SuperSetterElement processSuperSetter(SuperSetterElement spSetter, String subRequiredPath) {
		SetterElement subElement = spSetter.getSubElement();
		
		if(subElement instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull()) {
			subElement = new MapSetterElement();
		}
		
		if(subElement instanceof MapSetterElement mapSetter) {
			ensureRequiredField(mapSetter, subRequiredPath);
			
			if(spSetter instanceof IndexSetterElement indexSetter) {
				spSetter = new IndexSetterElement(indexSetter.getIndex(), mapSetter);
			}else {
				spSetter = new AppendSetterElement(mapSetter);
			}
		}
		
		return spSetter;
	}
	
	private void ensureRequiredField(MapSetterElement mapSetter, String requiredPath) {
		SetterUpdateContent setterContent = new SetterUpdateContent(mapSetter);
		
		if(!requiredPath.contains("[]")) {
			setterContent.putIfAbsent(clearField(requiredPath), new ValueSetterElement<>(null));
		}else {
			String nextArray = requiredPath.substring(0, requiredPath.indexOf("[]")+2);
			
			SetterElement nestedElement = setterContent.get(clearField(nextArray));
			
			if(nestedElement == null) {
				setterContent.putIfAbsent(clearField(requiredPath), new ValueSetterElement<>(null));
			}else if(nestedElement instanceof ArraySetterElement nextArraySetter) {
				String subPath = requiredPath.substring(nextArray.length()+1);
				
				processArraySetter(nextArraySetter, subPath);
			}
		}
		
		mapSetter.putAll(setterContent);
	}
	
	private UpdateContent processUnsetterUpdate(UpdateContent update, List<String> requiredFields) {
		update.getUnsetter().removeIf((f, s) -> {
			for(String field: requiredFields) {
				String cleanedField = clearField(field);
				
				if(cleanedField.startsWith(f) && s instanceof ValueUnsetterElement && !(s.getParent() instanceof IndexUnsetterElement)) {
					return true;
				}
			}
			
			return false;
		});
		
		return update;
	}
	
	private String normalizeField(String path) {
		return path.replaceAll("\\[.*?\\]", "[]");
	}
	
	private String clearField(String field) {
		return field.replaceAll("\\[.*?\\]", "");
	}
	
}
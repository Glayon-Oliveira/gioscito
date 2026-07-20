package com.lmlasmo.gioscito.scheme.property.support;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.content.PreContentProcessing;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.IndexUnsetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.PrimarySetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.ValueUnsetterElement;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.util.ContentHelper;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@PreContentProcessing
@RequiredArgsConstructor
public class RequiredInputInteceptor implements InputInteceptor {
	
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
		
		Set<String> paths = setterContent.keySet(true, true);
		
		for(String path: paths) {
			String targetPath = path.contains("[+]")
					? path.substring(0, path.indexOf("[+]")+3)
					: path;
			
			String normalizedTargetPath = normalizeArrayDecorator(targetPath);
			String cleanedTargetPath = normalize(targetPath);
			
			Set<String> fields = requiredFields.stream()
					.filter(f -> {
						if(f.contains("[]") && normalizedTargetPath.startsWith(f)) {
			                return true;
			            }

			            return f.startsWith(normalizedTargetPath)
			            		&& !f.substring(normalizedTargetPath.length()).startsWith("[]");
					})
					.collect(Collectors.toSet());

			if(fields.isEmpty()) {
				continue;
			}
			
			setterContent.compute(cleanedTargetPath, (f, v) -> {
				SetterUpdateContent subSetterContent = new SetterUpdateContent();
				
				for(String field: fields) {
					String cleanedField = normalize(field);
					
					if(cleanedField.length() <= cleanedTargetPath.length()) {
						continue;
					}
					
					if(v instanceof ArraySetterElement arraySetter) {
						String subPath = field.substring(normalizedTargetPath.length()+1);
						
						processArraySetter(arraySetter, subPath);
						continue;
					}else if(v instanceof AppendSetterElement append) {
						String subPath = field.substring(normalizedTargetPath.length()+1);
						
						v = processAppendSetter(append, subPath);
						continue;
					}
					
					SetterElement current = v;
					
					if(current instanceof IndexSetterElement indexSetter) {
						current = indexSetter.getSubElement();
					}
					
					if(current instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull()) {
						String subPath = field.substring(normalizedTargetPath.length()+1);
						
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
	
	private AppendSetterElement processAppendSetter(AppendSetterElement appendSetter, String subRequiredPath) {
		SetterElement subElement = appendSetter.getSubElement();
		
		if(subElement instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull()) {
			appendSetter = new AppendSetterElement(new MapSetterElement());
		}
		
		if(appendSetter.getSubElement() instanceof MapSetterElement mapSetter) {
			ensureRequiredField(mapSetter, subRequiredPath);
		}
		
		return appendSetter;
	}
	
	private void ensureRequiredField(MapSetterElement mapSetter, String requiredPath) {
		SetterUpdateContent setterContent = new SetterUpdateContent(mapSetter);
		
		if(!requiredPath.contains("[]")) {
			setterContent.putIfAbsent(normalize(requiredPath), new ValueSetterElement<>(null));
		}else {
			String nextArray = requiredPath.substring(0, requiredPath.indexOf("[]")+2);
			
			SetterElement innerElement = setterContent.get(normalize(nextArray));
			
			if(innerElement == null) {
				setterContent.putIfAbsent(normalize(requiredPath), new ValueSetterElement<>(null));
			}else if(innerElement instanceof ArraySetterElement nextArraySetter) {
				String subPath = requiredPath.substring(nextArray.length()+1);
				
				processArraySetter(nextArraySetter, subPath);
			}
		}
		
		mapSetter.putAll(setterContent);
	}
	
	private UpdateContent processUnsetterUpdate(UpdateContent update, List<String> requiredFields) {
		update.getUnsetter().removeIf((f, s) -> {
			for(String field: requiredFields) {
				String cleanedField = normalize(field);
				
				if(cleanedField.startsWith(f) && s instanceof ValueUnsetterElement && !(s.getParent() instanceof IndexUnsetterElement)) {
					return true;
				}
			}
			
			return false;
		});
		
		return update;
	}
	
	private String normalizeArrayDecorator(String path) {
		return path.replaceAll("\\[.*?\\]", "[]");
	}
	
	private String normalize(String field) {
		return field.replaceAll("\\[.*?\\]", "");
	}
	
}
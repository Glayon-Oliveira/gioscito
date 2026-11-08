package com.lmlasmo.gioscito.schema.property.support;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Function;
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
import com.lmlasmo.gioscito.core.flow.content.update.UnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueUnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent.KeyOptions;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.schema.property.SnapshotProperty.AliasPair;
import com.lmlasmo.gioscito.schema.property.support.SnapshotInputInterceptorFactory.FieldReference;
import com.lmlasmo.gioscito.util.ContentHelper;
import com.lmlasmo.gioscito.util.ContentHelper.SetterOperator;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SnapshotInputInterceptor implements InputInterceptor {
	
	@NonNull private Collection<FieldReference> references;
	@NonNull private CRUDRepository repository;

	@SuppressWarnings("unchecked")
	@Override
	public <U extends ReactiveSingler<R>, R> U intecept(U singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return ((U) singler.flatMap(c -> {
			if(c instanceof Content content) {
				return (U) createSnapshots(content, builder);
			}else if(c instanceof Map<?,?> map) {
				return (U) createSnapshots(new Content((Map<String, Object>) map), builder);
			}else if(c instanceof UpdateContent update) {
				return (U) updateSnapshots(update, builder);
			}
			
			return builder.build(c);
		}));
	}
	
	private ReactiveSingler<Content> createSnapshots(Content content, SinglerContextBuilder builder) {
		ReactiveSingler<Content> current = builder.build(content);
		
		for(FieldReference reference: references) {
			current = current.flatMap(c -> {
				Object value = c.getValue(reference.getName());
				
				if(value instanceof Collection<?> collection) {
					List<String> ids = collection.stream()
							.map(v -> v != null ? v.toString() : null)
							.collect(Collectors.toCollection(ArrayList::new));
					
					return createSnapshots(c, ids, reference.getCollection(), reference.getAliasPairs(), builder);
				}
				
				return createSnapshots(c, reference.getCollection(), value, reference.getAliasPairs(), builder);
			});
		}
		
		return current;
	}
	
	public <T> ReactiveSingler<Content> createSnapshots(Content content, String collectionName, Object id,
			Set<AliasPair> pairs, SinglerContextBuilder builder) {
		
		if(id == null) {
			Content current = content;
			
			for(AliasPair pair: pairs) {
				List<String> aliasParts = Arrays.asList(pair.getAlias().split("\\.", 2)[0]);
				
				current = applySnapshots(current, aliasParts.subList(0, 1), null);
			}
			
			return builder.build(current);
		}
		
		return repository.findById(collectionName, id.toString())
				.map(c -> {
					Content current = content;
					
					for(AliasPair pair: pairs) {
						List<String> aliasParts = Arrays.asList(pair.getAlias().split("\\."));
						List<String> pathParts = Arrays.asList(pair.getOrigin().split("\\."));
						
						current = extractAndApplySnapshots(c, current, pathParts, aliasParts);
					}
					
					return current;
				});
	}
	
	private ReactiveSingler<Content> createSnapshots(Content content, Collection<String> ids, String collectionName,
			Set<AliasPair> pairs, SinglerContextBuilder builder) {
		
		Map<String, Map<String, Object>> valuesMap = new HashMap<>();
		
		PsQuery query = PsQuery.of(PsCriteria.where("id").in(ids));
		
		return repository.find(collectionName, query)
				.operation(c -> {
					String id = c.getValue("id").toString();
					
					Map<String, Object> valueMap = new HashMap<>();
					
					for(AliasPair pair: pairs) {
						List<String> pathParts = Arrays.asList(pair.getOrigin().split("\\."));
						
						valueMap.put(pair.getAlias(), ContentHelper.extract(c, pathParts));
					}
					
					valuesMap.put(id, valueMap);
				})
				.then(builder.build(valuesMap))
				.map(m -> {
					Content current = content;
					
					AtomicInteger cc = new AtomicInteger(0);
					
					for(String id: ids) {
						Map<String, Object> valueMap = (id != null)
								? valuesMap.get(id.toString())
								: null;
						
						int index = cc.getAndIncrement();
						
						if(id == null) {
							for(AliasPair pair: pairs) {
								String first = pair.getAlias().split("\\.", 2)[0];
								
								current = createSnapshotsOnArray(current, index, first, null);
							}
						}else if(valueMap != null) {
							for(Entry<String, Object> ey: valueMap.entrySet()) {
								current = createSnapshotsOnArray(current, index, ey.getKey(), ey.getValue());
							}
						}
						
					}
					
					return current;
				});
	}
	
	@SuppressWarnings("unchecked")
	private Content createSnapshotsOnArray(Content content, int index, String alias, Object value) {
		List<String> aliasParts = new ArrayList<>(Arrays.asList(alias.split("\\.")));
		
		if(!content.getKeys().contains(aliasParts.get(0))) {
			ContentHelper.SetterOperator setter = new ContentHelper.SetterOperator(
					(full, parent, path, v) -> new ArrayList<>()
					);
			
			setter.setAutoCreateField(true);
			
			content = ContentHelper.onField(content, aliasParts.subList(0, 1), setter);
		}
		
		List<Object> snapshotArray = (List<Object>) content.getValue(aliasParts.get(0));
		
		while(snapshotArray.size() <= index) {
			snapshotArray.add(null);
		}
		
		if(aliasParts.size() == 1) {
			snapshotArray.set(index, value);
		}else {
			Map<String, Object> contentMap = null;
			
			if(snapshotArray.size() > index) {
				contentMap = (Map<String, Object>) snapshotArray.get(index);
			}
			
			if(snapshotArray.size() == index || contentMap == null) {
				contentMap = new HashMap<>();
			}
			
			Content contentItem = applySnapshots(
					new Content(contentMap),
					aliasParts.subList(1, aliasParts.size()),
					value);
			
			snapshotArray.set(index, contentItem.toMap());
		}
		
		return content;
	}
	
	private Content applySnapshots(Content content, List<String> aliasParts, Object value) {
		SetterOperator setter = new SetterOperator(
				(full, parent, path, v) -> value
				);
		
		setter.setAutoCreateField(true);
		setter.setAutoCreateStruct(true);
		
		return ContentHelper.onField(content, aliasParts, setter);
	}
	
	private Content extractAndApplySnapshots(Content from, Content to, List<String> pathParts, List<String> aliasParts) {
		Object value = ContentHelper.extract(from, pathParts);
		
		return applySnapshots(to, aliasParts, value);
	}
	
	public ReactiveSingler<UpdateContent> updateSnapshots(UpdateContent update, SinglerContextBuilder builder) {
		ReactiveSingler<UpdateContent> current = builder.build(update);
		
		KeyOptions options = KeyOptions.options()
				.usePathMode();
		
		for(FieldReference reference: references) {
			String fieldReference = reference.getName();
			String collectionName = reference.getCollection();
			Set<AliasPair> pairs = reference.getAliasPairs();
			
			current = current.flatMap(uc -> {
				Set<String> setterPathValue = uc.getSetter().keySet(options);
				Set<String> unsetterPathValue = uc.getUnsetter().keySet(options);
				
				String setterPathKey = setterPathValue.stream()
						.filter(k -> k.replaceFirst("\\[.*?\\]", "").equals(fieldReference))
						.findFirst()
						.orElse(null);
				
				String unsetterPathKey = unsetterPathValue.stream()
						.filter(k -> k.replaceFirst("\\[.*?\\]", "").equals(fieldReference))
						.findFirst()
						.orElse(null);
				
				if(setterPathKey != null) {
					SetterElement element = uc.getSetter().get(setterPathKey);
					
					if(element instanceof ValueSetterElement<?> valueSetter) {
						return setSnapshots(update, collectionName, valueSetter.getValue(), pairs, builder);
					}else if(element instanceof IndexSetterElement indexSetter) {
						int index = indexSetter.getIndex();
						SetterElement subElement = indexSetter.getSubElement();
						Object value = null;
						
						if(subElement instanceof ValueSetterElement<?> valueSetter) {
							value = valueSetter.getValue();
						}
						
						return setIndexSnapshots(update, collectionName, value, index, pairs, builder);
					}else if(element instanceof AppendSetterElement appendSetter) {
						SetterElement subElement = appendSetter.getSubElement();
						Object value = null;
						
						if(subElement instanceof ValueSetterElement<?> valueSetter) {
							value = valueSetter.getValue();
						}
						
						return setAppendSnapshots(update, collectionName, value, pairs, builder);
					}else if(element instanceof ArraySetterElement arraySetter) {
						Set<Object> ids = new LinkedHashSet<>();
						
						arraySetter.stream()
						.map(el -> {
							if(el instanceof ValueSetterElement<?> valueSetter) {
								return valueSetter.getValue();
							}
							
							return null;
						})
						.forEach(id -> ids.add(id));
						
						return setArraySnapshots(update, collectionName, ids, pairs, builder);
					}
				}else if(unsetterPathKey != null) {
					UnsetterElement element = uc.getUnsetter().get(unsetterPathKey);
					
					if(element instanceof IndexUnsetterElement indexUnsetter) {
						return unsetIndexSnapshots(update, collectionName, indexUnsetter.getIndex(), pairs, builder);
					}else {
						return unsetSnapshots(update, collectionName, pairs, builder);
					}
				}
				
				return builder.build(uc);
			});
		}
		
		return current;
	}
	
	private ReactiveSingler<UpdateContent> setSnapshots(UpdateContent update, String collectionName, Object id,
			Set<AliasPair> pairs, SinglerContextBuilder builder) {

		SetterUpdateContent setterContent = update.getSetter();
		
		if(id != null) {
			return repository.findById(collectionName, id.toString())
					.map(c -> {
						for(AliasPair pair: pairs) {
							Object value = ContentHelper.extract(c, Arrays.asList(pair.getOrigin().split("\\.")));
							
							setterContent.put(pair.getAlias(), UpdateContent.buildSetterElement(value));
						}
						
						return update;
					});
		}
		
		for(AliasPair pair: pairs) {
			setterContent.put(pair.getAlias().split("\\.", 2)[0], new ValueSetterElement<>(null));
		}
		
		return builder.build(update);
	}
	
	private ReactiveSingler<UpdateContent> setIndexSnapshots(UpdateContent update, String collectionName, Object id, int index,
			Set<AliasPair> pairs, SinglerContextBuilder builder) {

		return setSnapshots(update, collectionName, id, pairs, builder, el -> new IndexSetterElement(index, el));
	}
	
	private ReactiveSingler<UpdateContent> setAppendSnapshots(UpdateContent update, String collectionName, Object id,
			Set<AliasPair> pairs, SinglerContextBuilder builder) {

		return setSnapshots(update, collectionName, id, pairs, builder, el -> new AppendSetterElement(el));
	}
	
	private ReactiveSingler<UpdateContent> setSnapshots(UpdateContent update, String collectionName, Object id,
			Set<AliasPair> pairs, SinglerContextBuilder builder, Function<PrimarySetterElement, SetterElement> wrapper) {

		SetterUpdateContent setterContent = update.getSetter();
		
		BiConsumer<AliasPair, Object> applySnapshot = (a, v) -> {
			String alias = a.getAlias();
			String[] aliasParts = a.getAlias().split("\\.");
			
			String first = aliasParts[0];
			
			PrimarySetterElement nestedElement = null;
			
			if(v instanceof Collection<?>) {
				nestedElement = new ValueSetterElement<>(v);
			}else {
				nestedElement = (PrimarySetterElement) UpdateContent.buildSetterElement(v);
			}
			
			if(setterContent.containsKey(first) && aliasParts.length > 1) {
				if(v instanceof Collection<?>) {
					setterContent.put(alias, nestedElement);
				}else {
					setterContent.put(alias, nestedElement);
				}
			}else {
				PrimarySetterElement element = null;
				
				if(aliasParts.length == 1) {
					element = nestedElement;
				}else {
					element = SetterUpdateContent.buildMapSetterElement(
							String.join(".", Arrays.copyOfRange(aliasParts, 1, aliasParts.length)),
							nestedElement
							);
				}
				
				SetterElement provided = wrapper.apply(element);
				setterContent.put(first, provided);
			}
		};
		
		if(id != null) {
			return repository.findById(collectionName, id.toString())
					.map(c -> {
						for(AliasPair pair: pairs) {
							Object value = ContentHelper.extract(c, Arrays.asList(pair.getOrigin().split("\\.")));
							
							applySnapshot.accept(pair, value);
						}
						
						return update;
					});
		}
		
		for(AliasPair pair: pairs) {
			applySnapshot.accept(pair, null);
		}
		
		return builder.build(update);
	}
	
	private ReactiveSingler<UpdateContent> setArraySnapshots(UpdateContent update, String collectionName, Collection<?> ids,
			Set<AliasPair> pairs, SinglerContextBuilder builder) {

		Map<String, Map<String, Object>> valuesMap = new HashMap<>();
		
		PsQuery query = PsQuery.of(PsCriteria.where("id").in(ids));
		
		return repository.find(collectionName, query)
				.operation(c -> {
					String id = c.getValue("id").toString();
					
					Map<String, Object> valueMap = new HashMap<>();
					
					for(AliasPair pair: pairs) {
						List<String> pathParts = Arrays.asList(pair.getOrigin().split("\\."));
						
						valueMap.put(pair.getAlias(), ContentHelper.extract(c, pathParts));
					}
					
					valuesMap.put(id, valueMap);
				})
				.then(builder.build(valuesMap))
				.map(m -> {
					AtomicInteger cc = new AtomicInteger(0);
					
					Map<String, ArraySetterElement> arrayMap = new HashMap<>();
					
					for(Object id: ids) {
						Map<String, Object> valueMap = (id != null)
								? valuesMap.get(id.toString())
								: new HashMap<>();
						
						int index = cc.getAndIncrement();
						
						for(Entry<String, Object> ey: valueMap.entrySet()) {
							String alias = ey.getKey();
							String[] aliasParts = alias.split("\\.", 2);
							String first = aliasParts[0];
							
							arrayMap.compute(first, (k, ay) -> {
								if(ay == null) {
									ay = new ArraySetterElement();
								}
								
								if(aliasParts.length == 1) {
									ValueSetterElement<?> valueElement = new ValueSetterElement<>(ey.getValue());
									
									if(ay.size() == index) {
										ay.add(valueElement);
									}else {
										ay.set(index, valueElement);
									}
									
									return ay;
								}
								
								if(ay.size() == index) {
									SetterUpdateContent setterUpdate = new SetterUpdateContent();
									setterUpdate.put(aliasParts[1], UpdateContent.buildSetterElement(ey.getValue()));
									
									ay.add(new MapSetterElement(setterUpdate));
								}else {
									SetterElement setterElement = ay.get(index);
									
									if(setterElement instanceof MapSetterElement mapSetter) {
										SetterUpdateContent setterUpdate = new SetterUpdateContent(mapSetter);
										setterUpdate.put(aliasParts[1], UpdateContent.buildSetterElement(ey.getValue()));
										
										ay.set(index, new MapSetterElement(setterUpdate));
									}
								}
								
								return ay;
							});
						}
						
					}
					
					arrayMap.forEach(update.getSetter()::put);
					
					return update;
				});
	}
	
	private ReactiveSingler<UpdateContent> unsetSnapshots(UpdateContent update, String collectionName, Set<AliasPair> pairs,
			SinglerContextBuilder builder) {

		for(AliasPair pair: pairs) {
			String first = pair.getAlias().split("\\.", 2)[0];
			
			update.getUnsetter().put(first, new ValueUnsetterElement());
		}
		
		return builder.build(update);
	}
	
	private ReactiveSingler<UpdateContent> unsetIndexSnapshots(UpdateContent update, String collectionName, int index,
			Set<AliasPair> pairs, SinglerContextBuilder builder) {

		for(AliasPair pair: pairs) {
			String first = pair.getAlias().split("\\.", 2)[0];
			
			IndexUnsetterElement indexUnsetter = new IndexUnsetterElement(index, new ValueUnsetterElement());
			
			update.getUnsetter().put(first, indexUnsetter);
		}
		
		return builder.build(update);
	}
	
}
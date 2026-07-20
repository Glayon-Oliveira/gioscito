package com.lmlasmo.gioscito.data;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAmount;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.data.PsSort;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;
import com.lmlasmo.gioscito.publisher.SimpleReactiveSingler.SimpleReactiveBuilder;
import com.lmlasmo.gioscito.publisher.SimpleReactiveStream.SimpleStreamBuilder;

public class InMemoryCRUDRepository implements CRUDRepository {

	private final Map<String, Map<String, Content>> collections = new ConcurrentHashMap<>();
	
	public void clear() {
		collections.clear();
	}

	@Override
	public ReactiveSingler<Content> save(String collectionName, Content content) {
		Map<String, Content> collection = getCollection(collectionName);
		
		Map<String, Object> map = new HashMap<>(content.toMap());
		
		String id = UUID.randomUUID().toString();
		map.put("id", id);

		Content normalized = new Content(map);

		collection.put(id, normalized);
		
		return singler(normalized);
	}

	@Override
	public <T> ReactiveSingler<Content> updateById(String collectionName, String id, UpdateContent update) {
		Map<String, Content> collection = getCollection(collectionName);
		Content current = collection.get(id);

		if(current == null) {
			return emptySingler();
		}

		Content updated = applyUpdate(current, update);

		collection.put(id, updated);

		return singler(updated);
	}

	@Override
	public <T> ReactiveSingler<Long> update(String collectionName, PsQuery psQuery, UpdateContent update) {
		Map<String, Content> collection = getCollection(collectionName);

		List<Content> contents = findInternal(collectionName, psQuery);

		contents.forEach(current -> {
			String id = Objects.toString(current.getValue("id"));

			Content updated = applyUpdate(current, update);

			collection.put(id, updated);
		});

		return singler((long) contents.size());
	}


	@Override
	public ReactiveSingler<Long> delete(String collectionName, PsQuery psQuery) {
		Map<String, Content> collection = getCollection(collectionName);

		List<String> ids = findInternal(collectionName, psQuery).stream().map(c -> Objects.toString(c.getValue("id")))
				.toList();
		
		ids.forEach(collection::remove);
		
		return singler((long) ids.size());
		
	}

	@Override
	public ReactiveSingler<Long> deleteById(String collectionName, String id) {
		Map<String, Content> collection = getCollection(collectionName);
		
		Content removed = collection.remove(id);
		
		return singler(removed != null ? 1L : 0L);
	}


	@Override
	public ReactiveStream<Content> find(String collectionName, PsQuery psQuery) {
		return stream(findInternal(collectionName, psQuery));
	}

	@Override
	public ReactiveSingler<Content> findById(String collectionName, String id) {
		return singler(getCollection(collectionName).get(id));
	}

	@Override
	public ReactiveSingler<Boolean> exists(String collectionName, PsQuery psQuery) {
		boolean exists = !findInternal(collectionName, psQuery).isEmpty();

		return singler(exists);
	}

	private List<Content> findInternal(String collectionName, PsQuery query) {
		Stream<Content> stream = getCollection(collectionName).values().stream();

		if(query != null && !query.isEmpty()) {
			stream = stream.filter(c -> matches(c, query.getCriteria()));
		}

		if(query != null && query.getSort() != null) {
			stream = applySort(stream, query.getSort());
		}

		if(query != null && query.getStart() > 0) {
			stream = stream.skip(query.getStart() - 1);
		}

		if(query != null && query.getLimit() > 0) {
			stream = stream.limit(query.getLimit());
		}

		return stream.toList();
	}
	
	private boolean matches(Content content, PsCriteria criteria) {
		if(criteria == null) {
			return true;
		}
		
		return matches(content, criteria.getKey(), criteria.getCriteria(), criteria.getAndCriteriaChain(), criteria.getOrCriteriaChain());
	}
	
	@SuppressWarnings("unchecked")
	private boolean matches(Content content, String key, Map<String, Object> criteria, List<PsCriteria> andCriteria, List<PsCriteria> orCriteria) {
		Object field = getNestedValue(content.toMap(), key);
		
		boolean matched = false;
		
		for (Map.Entry<String, Object> entry : criteria.entrySet()) {
			String op = entry.getKey();
			Object value = entry.getValue();

			matched = switch(op) {

			case "$eq" -> {
				if(field instanceof Collection<?> col) {
					yield col.contains(value);
				}

				yield Objects.equals(field, value);
			}

			case "$gt" -> compareOperation(field, value, r -> r > 0);

			case "$gte" -> compareOperation(field, value, r -> r >= 0);

			case "$lt" -> compareOperation(field, value, r -> r < 0);

			case "$lte" -> compareOperation(field, value, r -> r <= 0);
			
			case "$in", "$nin" -> {
				if(!(value instanceof Collection<?> col)) {
					yield false;
				}
				
				boolean conteined = false;
				
				if(field instanceof Collection<?> fieldCol) {
					conteined = fieldCol.stream().anyMatch(col::contains);
				}else {
					conteined = col.contains(field);
				}
				
				yield op.equals("$in") ? conteined : !conteined;
			}

			case "$exists" -> {
				boolean bool = ((Boolean) value);
				
				boolean existed = false;
				String[] parts = key.split("\\.");
				
				Object current = content.toMap();
				
				for(int cc = 0; cc < parts.length; cc++) {
					String part = parts[cc];
					
					if(current instanceof Collection<?> col) {
						String subpath = String.join(".", Arrays.copyOfRange(parts, cc, parts.length));
						
						existed = col.stream()
								.anyMatch(i -> {
									if(i instanceof Map<?,?> itemMap) {
										return matches(new Content((Map<String, Object>) itemMap), PsCriteria.where(subpath).exists(bool));
									}
									return false;
								});
						break;
					}
					
					if(current instanceof Map<?, ?> currentMap) {
						if(!currentMap.containsKey(part)) {
							break;
						}
						
						current = currentMap.get(part);
					}
					
					if(cc == parts.length-1) {
						existed = true;
					}
				}
				
				
				yield bool == existed;
			}

			case "$regex" -> {
				if(field == null || value == null) {
					yield false;
				}
				
				yield (field instanceof String str)
					? Pattern.compile(Objects.toString(value)).matcher(str).matches()
					: false;
			}

			case "$not" -> {
				if(!(value instanceof Map<?, ?> map)) {
					yield false;
				}
				
				yield !matches(content, key, (Map<String, Object>) map, andCriteria, orCriteria);
			}

			default -> throw new IllegalArgumentException("Unsupported operator: " + op);
			};
		}

		for (PsCriteria and : andCriteria) {
			if(!matches(content, and.getKey(), and.getCriteria(), and.getAndCriteriaChain(), and.getOrCriteriaChain())) {
				matched = false;
				break;
			}
		}

		if(!orCriteria.isEmpty()) {
			for (PsCriteria or: orCriteria) {
				if(matches(content, or.getKey(), or.getCriteria(), or.getAndCriteriaChain(), or.getOrCriteriaChain())) {
					matched = true;
					break;
				}
			}
		}

		return matched;
	}

	/*private boolean matches(Content content, PsCriteria criteria) {
		if(criteria == null) {
			return true;
		}

		Object field = getNestedValue(content.toMap(), criteria.getKey());

		for (Map.Entry<String, Object> entry : criteria.getCriteria().entrySet()) {

			String op = entry.getKey();
			Object value = entry.getValue();

			boolean result = switch (op) {

			case "$eq" -> {
				if(field instanceof Collection<?> col) {
					yield col.contains(value);
				}

				yield Objects.equals(field, value);
			}

			case "$gt" -> compareOperation(field, value, r -> r > 0);

			case "$gte" -> compareOperation(field, value, r -> r >= 0);

			case "$lt" -> compareOperation(field, value, r -> r < 0);

			case "$lte" -> compareOperation(field, value, r -> r <= 0);

			case "$in" -> {
				if(!(value instanceof Collection<?> col)) {
					yield false;
				}
				
				if(field instanceof Collection<?> fieldCol) {
					yield fieldCol.stream().anyMatch(col::contains);
				}
				
				yield col.contains(field);
			}

			case "$nin" -> {
				if(!(value instanceof Collection<?> col)) {
					yield false;
				}

				if(field instanceof Collection<?> fieldCol) {
					yield fieldCol.stream().noneMatch(col::contains);
				}

				yield !col.contains(field);
			}

			case "$exists" -> ((Boolean) value) ? field != null : field == null;

			case "$regex" -> {

				if(field == null) {
					yield false;
				}

				yield Pattern.compile(Objects.toString(value)).matcher(Objects.toString(field)).find();
			}

			case "$not" -> {

				if(!(value instanceof Map<?, ?> map)) {
					yield false;
				}

				boolean innerMatched = true;

				for (Map.Entry<?, ?> inner : map.entrySet()) {

					String innerOp = Objects.toString(inner.getKey());

					Object innerValue = inner.getValue();

					boolean innerResult = switch (innerOp) {

					case "$eq" -> {
						if(field instanceof Collection<?> col) {
							yield col.contains(innerValue);
						}

						yield Objects.equals(field, innerValue);
					}

					case "$gt" -> compareOperation(field, innerValue, r -> r > 0);

					case "$gte" -> compareOperation(field, innerValue, r -> r >= 0);

					case "$lt" -> compareOperation(field, innerValue, r -> r < 0);

					case "$lte" -> compareOperation(field, innerValue, r -> r <= 0);

					case "$in" -> {
						if(!(innerValue instanceof Collection<?> col)) {
							yield false;
						}

						if(field instanceof Collection<?> fieldCol) {

							yield fieldCol.stream().anyMatch(col::contains);
						}

						yield col.contains(field);
					}

					case "$nin" -> {

						if(!(innerValue instanceof Collection<?> col)) {
							yield false;
						}

						if(field instanceof Collection<?> fieldCol) {

							yield fieldCol.stream().noneMatch(col::contains);
						}

						yield !col.contains(field);
					}

					case "$regex" -> {

						if(field == null) {
							yield false;
						}

						yield Pattern.compile(Objects.toString(innerValue)).matcher(Objects.toString(field)).find();
					}

					default -> throw new IllegalArgumentException("Unsupported operator inside $not: " + innerOp);
					};

					if(!innerResult) {
						innerMatched = false;
						break;
					}
				}

				yield !innerMatched;
			}

			default -> throw new IllegalArgumentException("Unsupported operator: " + op);
			};

			if(!result) {
				return false;
			}
		}

		for (PsCriteria and : criteria.getAndCriteriaChain()) {

			if(!matches(content, and)) {
				return false;
			}
		}

		if(!criteria.getOrCriteriaChain().isEmpty()) {

			boolean matched = false;

			for (PsCriteria or : criteria.getOrCriteriaChain()) {

				if(matches(content, or)) {
					matched = true;
					break;
				}
			}

			if(!matched) {
				return false;
			}
		}

		return true;
	}*/

	@SuppressWarnings("rawtypes")
	private Stream<Content> applySort(Stream<Content> stream, PsSort sort) {
		Comparator<Content> comparator = null;

		for (String property: sort.getProperties()) {
			Comparator<Content> current = Comparator.comparing(
					c -> (Comparable) getNestedValue(c.toMap(), property),
					Comparator.nullsLast(Comparator.naturalOrder())
					);

			if(!sort.isAsc()) {
				current = current.reversed();
			}

			comparator = comparator == null ? current : comparator.thenComparing(current);
		}

		if(comparator == null) {
			return stream;
		}

		return stream.sorted(comparator);
	}

	private <T> Content applyUpdate(Content content, UpdateContent update) {
		Map<String, Object> map = normalizeContentMap(content);
		
		update.getSetter().pathValueMap().forEach((k, v) -> setNestedValue(map, k, v));
		update.getUnsetter().pathValueMap().forEach((k, v) -> unsetNestedValue(map, k, (boolean) v));

		return new Content(map);
	}

	@SuppressWarnings("unchecked")
	private Object getNestedValue(Map<String, Object> map, String path) {
		String[] parts = path.split("\\.");

		Object current = map;

		for(int cc = 0; cc < parts.length; cc++) {
			String part = parts[cc];
			
			if(current instanceof Map<?, ?> currentMap) {
				current = currentMap.get(part);
			}
			
			if(current instanceof Collection<?> col) {
				if(cc == parts.length-1) {
					current = col;
					break;
				}
				
				String subPath = String.join(".", Arrays.copyOfRange(parts, cc+1, parts.length));
				
				List<Object> list = new ArrayList<>();
				
				for(Object item: col) {
					if(item instanceof Map<?,?> itemMap) {
						list.add(getNestedValue((Map<String, Object>) itemMap, subPath));
					}
				}
				
				current = list;
				break;
			}
			
			if(current == null) {
				break;
			}
		}

		return current;
	}

	@SuppressWarnings("unchecked")
	private void setNestedValue(Map<String, Object> map, String path, Object value) {
		String[] parts = path.split("\\.", 3);
		String part = parts[0];
		String cleanedPart = part.replaceAll("\\[.*?\\]", "");
		
		Matcher indexMatcher = Pattern.compile(".*?\\[(\\d+)\\]").matcher(part);
		
		Object field = map.get(cleanedPart);
		
		if(parts.length == 1 && part.contains("[+]")) {
			if(field == null) {
				field = new ArrayList<>();
			}else if(field instanceof Collection<?> collection) {
				field = new ArrayList<>(collection);
			}
			
			if(field instanceof List<?> l) {
				List<Object> list = (List<Object>) l;
				list.add(value);
			}
			
			map.put(cleanedPart, field);
		}else if(indexMatcher.matches()) {
			Integer index = Integer.parseInt(indexMatcher.group(1));
			
			if(field instanceof Collection<?> collection && collection.size() > index) {
				List<Object> list = new ArrayList<>(collection);
				
				if(parts.length == 1) {
					list.set(index, value);
				}else {
					Object item = list.get(index);
					
					Map<String, Object> itemMap = new HashMap<>();
					
					if(item != null && item instanceof Map<?,?> m) {
						itemMap.putAll((Map<? extends String, ? extends Object>) m);
					}
					
					setNestedValue(
							itemMap,
							String.join(".", Arrays.copyOfRange(parts, 1, parts.length)),
							value);
					
					if(!itemMap.isEmpty()) {
						list.set(index, itemMap);
					}
				}
				
				map.put(cleanedPart, list);
			}
		}else if(parts.length > 1) {
			if(field == null) {
				field = new HashMap<String, Object>();
			}
			
			if(field != null && field instanceof Map<?,?> m) {
				setNestedValue(
						(Map<String, Object>) m,
						String.join(".", Arrays.copyOfRange(parts, 1, parts.length)),
						value);
			}
			
			map.put(cleanedPart, field);
		}else if(parts.length == 1) {
			map.put(cleanedPart, value);
		}
	}
	
	@SuppressWarnings("unchecked")
	private void unsetNestedValue(Map<String, Object> map, String path, boolean remove) {
		if(!remove) {
			return;
		}
		
		String[] parts = path.split("\\.", 3);
		String part = parts[0];
		String cleanedPart = part.replaceAll("\\[.*?\\]", "");
		
		Matcher indexMatcher = Pattern.compile(".*?\\[(\\d+)\\]").matcher(part);
		
		if(parts.length == 1 && !indexMatcher.matches()) {
			map.remove(cleanedPart);
		}else if(indexMatcher.matches()) {
			int index = Integer.parseInt(indexMatcher.group(1));
			
			if(map.get(cleanedPart) instanceof Collection<?> collection && collection.size() > index) {
				List<Object> list = new ArrayList<>(collection);
				
				if(parts.length == 1) {
					list.remove(index);
				}else if(list.get(index) instanceof Map<?,?> m) {
					m = new HashMap<>(m);
					
					unsetNestedValue(
							(Map<String, Object>) m,
							String.join(".", Arrays.copyOfRange(parts, 1, parts.length)),
							remove
							);
					
					list.set(index, m);
				}
				
				map.put(cleanedPart, list);
			}
		}else if(map.get(cleanedPart) instanceof Map<?,?> m) {
			m = new HashMap<>(m);
			
			unsetNestedValue(
					(Map<String, Object>) m,
					String.join(".", Arrays.copyOfRange(parts, 1, parts.length)),
					remove
					);
			
			map.put(cleanedPart, m);
		}
	}

	private boolean compareOperation(Object field, Object value, Predicate<Integer> predicate) {
		if(field instanceof Collection<?> col) {
			for (Object item : col) {

				int result = compare(item, value);

				if(predicate.test(result)) {
					return true;
				}
			}

			return false;
		}

		return predicate.test(compare(field, value));
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private int compare(Object a, Object b) {
		if(a == null || b == null) {
			return -1;
		}

		if(a instanceof Number na && b instanceof Number nb) {
			return Double.compare(na.doubleValue(), nb.doubleValue());
		}

		return ((Comparable) a).compareTo(b);
	}

	private Map<String, Content> getCollection(String name) {
		return collections.computeIfAbsent(name, k -> new ConcurrentHashMap<>());
	}

	@SuppressWarnings("unchecked")
	private Map<String, Object> normalizeContentMap(Content content) {
		Map<String, Object> map = new HashMap<>(content.toMap());
		
		for(Entry<String, Object> ey: map.entrySet()) {
			if(ey.getValue() instanceof Map) {
				Map<String, Object> contentMap = new HashMap<>((Map<String, Object>) ey.getValue());
				map.put(ey.getKey(), normalizeContentMap(new Content(contentMap)));
			}else if(ey.getValue() instanceof Collection collection) {
				List<Object> list = new ArrayList<>(collection);
				
				for(int cc = 0; cc < list.size(); cc++) {
					Object value = list.get(cc);
					
					if(value instanceof Map) {
						Map<String, Object> contentMap = new HashMap<>((Map<String, Object>) value);
						list.set(cc, normalizeContentMap(new Content(contentMap)));
					}
				}
				
				map.put(ey.getKey(), list);
			}
		}
		
		return map;
	}

	private <T> ReactiveSingler<T> singler(T value) {
		return new SimpleReactiveBuilder().build(value);
	}

	private <T> ReactiveStream<T> stream(Iterable<T> values) {
		return new SimpleStreamBuilder().build(values);
	}

	@SuppressWarnings("unchecked")
	private <T> ReactiveSingler<T> emptySingler() {
		return new SimpleReactiveBuilder().empty().as(v -> (ReactiveSingler<T>) v);
	}

}
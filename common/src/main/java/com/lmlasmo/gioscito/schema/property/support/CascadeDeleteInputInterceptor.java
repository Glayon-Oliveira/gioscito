package com.lmlasmo.gioscito.schema.property.support;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.schema.property.CascadeDeleteProperty;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType.References;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CascadeDeleteInputInterceptor implements InputInterceptor {
	
	@NonNull private String collectionName;
	@NonNull private CRUDRepository repository;
	
	Set<String> restrictedDeletePaths = new HashSet<>();
	
	public CascadeDeleteInputInterceptor(String collectionName, CRUDRepository repository, @NonNull References references) {
		this(collectionName, repository);
		
		references.getReferencePaths()
		.forEach(this::addRestrictedPath);
	}
	
	private void addRestrictedPath(String path, CascadeDeleteProperty cascade) {
		if(!cascade.isAllow()) {
			restrictedDeletePaths.add(path);
		}
	}
	
	@Override
	public <T extends ContentDefinition> ReactiveSingler<T> intecept(ReactiveSingler<T> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler
				.flatMap(c -> process(builder).then(builder.build(c)))
				.ifEmpty(process(builder));
	}
	
	@SuppressWarnings("unchecked")
	private <T> ReactiveSingler<T> process(SinglerContextBuilder builder) {
		return builder.context(ctx -> {
			if(!ctx.containsKey("id")) {
				PsQuery query = (PsQuery) ctx.get("query");
				
				ReactiveSingler<List<String>> foundIds = repository.find(collectionName, query)
						.map(c1 -> c1.getValue("id").toString())
						.toSingler()
						.flatMap(ids ->
							verifyRestriction(ids, builder)
							.then(builder.build(ids))
						);
				
				return (ReactiveSingler<T>) foundIds.flatMap(ids -> {
					return builder.empty()
							.contextWriter(wctx -> wctx.put("referencedCollectionIds", ids));
				});
			}
			
			return (ReactiveSingler<T>) verifyRestriction(List.of(ctx.get("id").toString()), builder)
					.contextWriter(wctx -> wctx.put("referencedCollectionIds", List.of(ctx.get("id"))));
		});
	}
	
	private ReactiveSingler<Void> verifyRestriction(List<String> ids, SinglerContextBuilder builder) {
		if(restrictedDeletePaths.isEmpty()) {
			return builder.empty();
		}
		
		PsQuery existQuery = PsQuery.of((ids.size() == 1)
					? PsCriteria.where("id").eq(ids.get(0))
					: PsCriteria.where("id").in(ids) 
				);
		
		Set<Entry<String, PsQuery>> collectionQueries = restrictedDeletePaths.stream()
				.map(p -> {
					String collection = p.substring(0, p.indexOf("."));
					String field = p.substring(p.indexOf(".")+1);
					
					PsQuery query = PsQuery.of((ids.size() == 1)
								? PsCriteria.where(field).eq(ids.get(0))
								: PsCriteria.where(field).in(ids)
							);
					
					return Map.entry(collection, query);
				})
				.collect(Collectors.toSet());
		
		return repository.exists(collectionName, existQuery)
				.filter(Boolean::booleanValue)
				.flatMapMany(e -> builder.stream().build(collectionQueries))
				.flatMap(ey ->
					repository.exists(ey.getKey(), ey.getValue())
					.flatMap(e -> e 
							? builder.error(() -> new DeleteRestrictedException("Delete cannot be completed: have dependency documents of target documents"))
							: builder.empty()
					)
				)
				.then(builder.empty());
				
	}
	
}
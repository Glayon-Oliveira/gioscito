package com.lmlasmo.gioscito.scheme.property.support;

import java.util.List;

import com.lmlasmo.gioscito.core.flow.crud.hook.OnDelete;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnDeleteFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType.References;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CascadeDeleteHook implements OnDeleteFactory {
	
	@NonNull private CRUDRepository repository;

	@SuppressWarnings("unchecked")
	@Override
	public OnDelete create(CollectionScheme collection) {
		References references = collection.getAttributes()
				.stream()
				.filter(References.class::isInstance)
				.map(References.class::cast)
				.findFirst()
				.get();
		
		return delete -> {
			SinglerContextBuilder builder = delete.getBuilder();
			
			return delete.flatMap(n -> {
				if(n == 0) return builder.build(n);
				
				return builder.context(ctx -> {
					List<String> foundIds = (List<String>) ctx.get("referencedCollectionIds");
					
					ReactiveSingler<Long> deletedCount = builder.build(0L);
					
					for(String path: references.getReferencePaths().keySet()) {
						deletedCount = deletedCount.flatMap(t -> {
							String collectionName = path.split("\\.")[0];
							String field = path.replace(collectionName+".", "");
							
							PsQuery query = PsQuery.of(PsCriteria.where(field).in(foundIds));
							
							return repository.delete(collectionName, query)
									.map(st -> Long.sum(t, st));
						});
					}
					
					return deletedCount.then(builder.build(n));
				});
			});
		};
	}

	@Override
	public boolean supports(CollectionScheme collection) {
		return collection.getAttributes().stream().anyMatch(References.class::isInstance);
	}
	
}
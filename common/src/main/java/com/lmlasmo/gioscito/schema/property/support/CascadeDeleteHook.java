package com.lmlasmo.gioscito.schema.property.support;

import java.util.List;

import com.lmlasmo.gioscito.core.flow.FlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.WithFlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnDelete;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnDeleteFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType.References;

import lombok.NonNull;

public class CascadeDeleteHook implements OnDeleteFactory, WithFlowBuilderContext {
	
	private CRUDRepository repository;
	
	@Override
	public void setContext(@NonNull FlowBuilderContext context) {
		this.repository = context.getRepository();
	}

	@SuppressWarnings("unchecked")
	@Override
	public OnDelete create(CollectionSchema collection) {
		if(this.repository == null) {
			throw new IllegalStateException("The context was not provided");
		}
		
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
	public boolean supports(CollectionSchema collection) {
		return collection.getAttributes().stream().anyMatch(References.class::isInstance);
	}
	
}
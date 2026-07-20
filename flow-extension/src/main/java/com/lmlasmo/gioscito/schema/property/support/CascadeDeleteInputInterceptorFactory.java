package com.lmlasmo.gioscito.schema.property.support;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType.References;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CascadeDeleteInputInterceptorFactory implements InputInterceptorFactory {
	
	@NonNull private CRUDRepository repository;

	@Override
	public InputInterceptor create(CollectionSchema collection) {
		References references = collection.getAttributes()
				.stream()
				.filter(References.class::isInstance)
				.map(References.class::cast)
				.findFirst()
				.get();
		
		return new CascadeDeleteInputInterceptor(collection.getName(), repository, references);
	}

	@Override
	public boolean supports(CollectionSchema collection, CRUDOperationType type) {
		return type == CRUDOperationType.DELETE &&
				collection.getAttributes().stream().anyMatch(References.class::isInstance);
	}
	
}
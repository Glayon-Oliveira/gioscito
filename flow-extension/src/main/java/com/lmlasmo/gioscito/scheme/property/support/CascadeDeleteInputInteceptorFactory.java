package com.lmlasmo.gioscito.scheme.property.support;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType.References;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CascadeDeleteInputInteceptorFactory implements InputInteceptorFactory {
	
	@NonNull private CRUDRepository repository;

	@Override
	public InputInteceptor create(CollectionScheme collection) {
		References references = collection.getAttributes()
				.stream()
				.filter(References.class::isInstance)
				.map(References.class::cast)
				.findFirst()
				.get();
		
		return new CascadeDeleteInputInteceptor(collection.getName(), repository, references);
	}

	@Override
	public boolean supports(CollectionScheme collection, CRUDOperationType type) {
		return type == CRUDOperationType.DELETE &&
				collection.getAttributes().stream().anyMatch(References.class::isInstance);
	}
	
}
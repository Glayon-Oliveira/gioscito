package com.lmlasmo.gioscito.schema.type.support;

import java.util.Map;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionReferenceInputInterceptorFactory implements InputInterceptorFactory {
	
	@NonNull private CRUDRepository repository;

	@Override
	public InputInterceptor create(CollectionSchema collection) {
		Map<String, String> fields = collection.getFields()
				.stream()
				.filter(f -> {
					if(f.getType() instanceof CollectionReferenceType reference) {
						return reference.getCollectionName().equals(collection.getName());
					}
					
					return false;
				})
				.collect(Collectors.toMap(
						FieldSchema::getName, 
						f -> ((CollectionReferenceType) f.getType()).getCollectionName()
						));
		
		return new CollectionReferenceInputInterceptor(repository, fields);
	}

	@Override
	public boolean supports(CollectionSchema collection, CRUDOperationType type) {
		if(type == CRUDOperationType.UPDATE) {
			return collection.getFields()
					.stream()
					.anyMatch(f -> f.getType() instanceof CollectionReferenceType);
		}
		
		return false;
	}
	
}
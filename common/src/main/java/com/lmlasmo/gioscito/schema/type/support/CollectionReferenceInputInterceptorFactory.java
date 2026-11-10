package com.lmlasmo.gioscito.schema.type.support;

import java.util.Map;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.FlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.WithFlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;

public class CollectionReferenceInputInterceptorFactory implements InputInterceptorFactory, WithFlowBuilderContext {
	
	private CRUDRepository repository;
	
	@Override
	public void setContext(FlowBuilderContext context) {
		this.repository = context.getRepository();
	}

	@Override
	public InputInterceptor create(CollectionSchema collection) {
		if(repository == null) {
			throw new IllegalStateException("The context was not provided");
		}
		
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
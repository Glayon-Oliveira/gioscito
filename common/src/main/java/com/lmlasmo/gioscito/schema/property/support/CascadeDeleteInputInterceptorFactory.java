package com.lmlasmo.gioscito.schema.property.support;

import com.lmlasmo.gioscito.core.flow.FlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.WithFlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType.References;

import lombok.NonNull;
import lombok.Setter;

public class CascadeDeleteInputInterceptorFactory implements InputInterceptorFactory, WithFlowBuilderContext {

	@Setter
	@NonNull
	private FlowBuilderContext context;

	@Override
	public InputInterceptor create(CollectionSchema collection) {
		if(context == null) {
			throw new IllegalStateException("The context was not provided");
		}
		
		References references = collection.getAttributes()
				.stream()
				.filter(References.class::isInstance)
				.map(References.class::cast)
				.findFirst()
				.get();
		
		return new CascadeDeleteInputInterceptor(collection.getName(), context.getRepository(), references);
	}

	@Override
	public boolean supports(CollectionSchema collection, CRUDOperationType type) {
		return type == CRUDOperationType.DELETE &&
				collection.getAttributes().stream().anyMatch(References.class::isInstance);
	}
	
}
package com.lmlasmo.gioscito.schema.property.support;

import com.lmlasmo.gioscito.core.flow.FlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.WithFlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.data.CRUDInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDOperationType;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType.References;

import lombok.NonNull;
import lombok.Setter;

@CRUDInterceptorFactory(value = CRUDOperationType.DELETE, onlyCRUD = true)
public class CascadeDeleteInputInterceptorFactory implements InputInterceptorFactory, WithFlowBuilderContext {

	@Setter
	@NonNull
	private FlowBuilderContext context;

	@Override
	public InputInterceptor create(StructSchema struct, PipeSchema pipe) {
		return create((CollectionSchema) struct);
	}

	@Override
	public InputInterceptor create(StructSchema struct, PipeStep pipe) {
		return create((CollectionSchema) struct);
	}
	
	private InputInterceptor create(CollectionSchema collection) {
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
	public boolean supports(StructSchema struct, PipeSchema pipe) {
		return supports((CollectionSchema) struct);
	}

	@Override
	public boolean supports(StructSchema struct, PipeStep step) {
		return supports((CollectionSchema) struct);
	}
	
	private boolean supports(CollectionSchema collection) {
		if(context == null) {
			throw new IllegalStateException("The context was not provided");
		}
		
		return collection.getAttributes()
				.stream().anyMatch(References.class::isInstance);
	}
	
}
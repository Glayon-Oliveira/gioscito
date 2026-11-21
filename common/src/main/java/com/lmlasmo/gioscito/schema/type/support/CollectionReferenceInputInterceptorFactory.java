package com.lmlasmo.gioscito.schema.type.support;

import java.util.Map;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.FlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.WithFlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.data.CRUDInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;

@CRUDInterceptorFactory({CRUDOperationType.CREATE, CRUDOperationType.UPDATE})
public class CollectionReferenceInputInterceptorFactory implements InputInterceptorFactory, WithFlowBuilderContext {
	
	private CRUDRepository repository;
	
	@Override
	public void setContext(FlowBuilderContext context) {
		this.repository = context.getRepository();
	}

	@Override
	public InputInterceptor create(StructSchema struct, PipeSchema pipe) {
		return create((CollectionSchema) struct);
	}

	@Override
	public InputInterceptor create(StructSchema struct, PipeStep pipe) {
		return create((CollectionSchema) struct);
	}
	
	private InputInterceptor create(CollectionSchema collection) {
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
	public boolean supports(StructSchema struct, PipeSchema pipe) {
		return supports(struct);
	}

	@Override
	public boolean supports(StructSchema struct, PipeStep step) {
		return supports(struct);
	}
	
	private boolean supports(StructSchema struct) {
		if(struct instanceof CollectionSchema collection) {
			return collection.getFields()
					.stream()
					.anyMatch(f -> f.getType() instanceof CollectionReferenceType);
		}
		
		return false;
	}
	
}
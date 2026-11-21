package com.lmlasmo.gioscito.schema.property.support;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.FlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.WithFlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.data.CRUDInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDOperationType;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.schema.property.SnapshotProperty;
import com.lmlasmo.gioscito.schema.property.SnapshotProperty.AliasPair;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@CRUDInterceptorFactory(value = {CRUDOperationType.CREATE, CRUDOperationType.UPDATE}, onlyCRUD = true)
public class SnapshotInputInterceptorFactory implements InputInterceptorFactory, WithFlowBuilderContext {
	
	@Setter
	@NonNull
	private FlowBuilderContext context;

	@Getter
	@RequiredArgsConstructor
	static final class FieldReference {
		
		@NonNull private String name;
		@NonNull private String collection;
		@NonNull private Set<AliasPair> aliasPairs;
		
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
		if(this.context == null) {
			throw new IllegalStateException("The context was not provided");
		}
		
		List<FieldReference> references = new ArrayList<>();
		
		for(FieldSchema field: collection.getFields()) {
			SnapshotProperty snapshot = ExtractHelper.extractProperty(field, SnapshotProperty.class)
					.orElse(null);
			
			if(snapshot == null) continue;
			
			String fieldName = field.getName();
			Set<AliasPair> aliasPairs = snapshot.getAliasPairs();
			
			FieldType type = field.getType();
			
			if(type instanceof ArrayType arrayType) {
				type = arrayType.getSubType();
			}
			
			if(type instanceof CollectionReferenceType referenceType) {
				String collectionName = referenceType.getCollectionName();
				
				FieldReference reference = new FieldReference(fieldName, collectionName, aliasPairs);
				references.add(reference);
			}
		}
		
		return new SnapshotInputInterceptor(references, context.getRepository());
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
		return struct.getFields()
				.stream()
				.anyMatch(f -> ExtractHelper.extractProperty(f, SnapshotProperty.class).isPresent());
	}
	
}
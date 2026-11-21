package com.lmlasmo.gioscito.schema.property.support;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDOperationType;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.property.UpdatedProperty;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

@CRUDInterceptorFactory(value = CRUDOperationType.UPDATE)
public class UpdatedInputInterceptorFactory implements InputInterceptorFactory {

	@Override
	public InputInterceptor create(StructSchema struct, PipeSchema pipe) {
		return create((CollectionSchema) struct);
	}

	@Override
	public InputInterceptor create(StructSchema struct, PipeStep pipe) {
		return create((CollectionSchema) struct);
	}
	
	private InputInterceptor create(CollectionSchema collection) {
		Set<String> restrictedFields = extractRestrictedFields(collection.getFields());
		
		return new UpdatedInputInterceptor(restrictedFields);
	}

	@Override
	public boolean supports(StructSchema struct, PipeSchema pipe) {
		return supports( struct);
	}
	
	@Override
	public boolean supports(StructSchema struct, PipeStep step) {
		return supports(struct);
	}

	private boolean supports(StructSchema struct) {
		return !extractRestrictedFields(struct.getFields()).isEmpty();
	}
	
	private Set<String> extractRestrictedFields(Set<FieldSchema> fields) {
		Set<String> updatedFields = new HashSet<>();
		
		for(FieldSchema field: fields) {
			Optional<UpdatedProperty> property = ExtractHelper.extractProperty(field, UpdatedProperty.class);
			
			if(property.isPresent() && !property.get().isActive()) {
				updatedFields.add(field.getName());
				continue;
			}
			
			if(field.getType() instanceof ArrayType arrayType) {
				FieldSchema arrayField = new FieldSchema(
						field.getName()+"[]", 
						arrayType.getSubType(), 
						field.getProperties(), 
						field.getConstraints());
				
				updatedFields.addAll(extractRestrictedFields(Set.of(arrayField)));
			}else if(field.getType() instanceof StructType structType) {
				extractRestrictedFields(structType.getStructSchema().getFields())
				.stream()
				.map(f -> String.join(".", field.getName(), f))
				.forEach(updatedFields::add);
			}
		}
		
		return updatedFields;
	}
	
}
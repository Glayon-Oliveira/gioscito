package com.lmlasmo.gioscito.schema.property.support;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDOperationType;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.property.ReadonlyProperty;
import com.lmlasmo.gioscito.schema.property.ReadonlyProperty.OnUpdateOperation;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

@CRUDInterceptorFactory({CRUDOperationType.CREATE, CRUDOperationType.UPDATE})
public class ReadonlyInputInterceptorFactory implements InputInterceptorFactory {

	@Override
	public InputInterceptor create(StructSchema struct, PipeSchema pipe) {
		return create(struct);
	}

	@Override
	public InputInterceptor create(StructSchema struct, PipeStep pipe) {
		return create(struct);
	}
	
	private InputInterceptor create(StructSchema struct) {
		Map<String, OnUpdateOperation> readonlyFields = extractReadonlyFields(struct.getFields());
		return new ReadonlyInputInterceptor(readonlyFields);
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
		return !extractReadonlyFields(struct.getFields()).isEmpty();
	}
	
	private Map<String, OnUpdateOperation> extractReadonlyFields(Set<FieldSchema> fields) {
		Map<String, OnUpdateOperation> readonlyFields = new HashMap<>();
		
		for(FieldSchema field: fields) {
			Optional<ReadonlyProperty> property = ExtractHelper.extractProperty(field, ReadonlyProperty.class);
			
			if(property.isPresent()) {
				readonlyFields.put(field.getName(), property.get().getOperation());
			}
			
			if(field.getType() instanceof ArrayType arrayType) {
				FieldType subType = arrayType.getSubType();
				
				FieldSchema fakeField = new FieldSchema(
						field.getName()+"[]", 
						subType, 
						field.getProperties(), 
						field.getConstraints());
				
				readonlyFields.putAll(extractReadonlyFields(Set.of(fakeField)));
			}else if(field.getType() instanceof StructType structType) {
				extractReadonlyFields(structType.getStructSchema().getFields())
				.entrySet()
				.stream()
				.map(ey -> {
					return Map.entry(
							String.join(".", field.getName(), ey.getKey()),
							ey.getValue()
							);
				})
				.forEach(ey -> readonlyFields.put(ey.getKey(), ey.getValue()));
			}
		}
		
		return readonlyFields;
	}
	
}
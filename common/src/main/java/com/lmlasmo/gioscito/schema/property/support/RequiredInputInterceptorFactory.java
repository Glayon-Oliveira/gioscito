package com.lmlasmo.gioscito.schema.property.support;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDOperationType;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.property.RequiredProperty;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

@CRUDInterceptorFactory({CRUDOperationType.CREATE, CRUDOperationType.UPDATE})
public class RequiredInputInterceptorFactory implements InputInterceptorFactory {

	@Override
	public InputInterceptor create(StructSchema struct, PipeSchema pipe) {
		return create(struct);
	}

	@Override
	public InputInterceptor create(StructSchema struct, PipeStep pipe) {
		return create(struct);
	}
	
	private InputInterceptor create(StructSchema struct) {
		List<String> requiredFields = keepLeafPaths(extractNestedFields(struct.getFields()));
		
		return new RequiredInputInterceptor(new ArrayList<>(requiredFields));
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
		return !extractNestedFields(struct.getFields()).isEmpty();
	}
	
	private Set<String> extractNestedFields(Set<FieldSchema> fields) {
		Set<String> requiredFields = new HashSet<>();
		
		for(FieldSchema field: fields) {
			Optional<RequiredProperty> property = ExtractHelper.extractProperty(field, RequiredProperty.class);
			
			if(property.isPresent()) {
				requiredFields.add(field.getName());
			}
			
			if(field.getType() instanceof ArrayType arrayType) {
				FieldSchema fakeField = new FieldSchema(
						field.getName()+"[]", 
						arrayType.getSubType(), 
						field.getProperties(), 
						field.getConstraints());
				
				requiredFields.addAll(extractNestedFields(Set.of(fakeField)));
			}else if(field.getType() instanceof StructType structType) {
				extractNestedFields(structType.getStructSchema().getFields())
				.stream()
				.map(f -> {
					return String.join(".", field.getName(), f);
				})
				.forEach(requiredFields::add);
			}
			
		}
		
		return requiredFields;
	}
	
	private List<String> keepLeafPaths(Set<String> paths) {
	    return paths.stream()
	            .filter(path ->
	                paths.stream()
	                    .filter(other -> !other.equals(path))
	                    .noneMatch(other ->
	                        other.startsWith(path + ".")
	                        || other.startsWith(path + "[].")
	                    )
	            )
	            .toList();
	}
			
}
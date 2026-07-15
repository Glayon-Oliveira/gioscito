package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.StructReferenceType;
import com.lmlasmo.gioscito.core.schema.StructType;

class StructReferenceTransformer {

	public FullSchema transform(FullSchema schema) {
		Set<CollectionSchema> collections = new HashSet<>();
		Set<StructSchema> structs = new HashSet<>();
		
		for(StructSchema struct: schema.getStructs()) {
			Set<FieldSchema> fields = transform(struct.getFields(), schema.getStructs());
			struct = new StructSchema(struct.getName(), fields);
			structs.add(struct);
		}
		
		for(CollectionSchema collection: schema.getCollections()) {
			Set<FieldSchema> fields = transform(collection.getFields(), structs);
			collection = new CollectionSchema(collection.getName(), fields, collection.getAttributes());
			collections.add(collection);
		}
		
		return new FullSchema(collections, structs, schema.getResources());
	}
	
	private Set<FieldSchema> transform(Set<FieldSchema> fields, Set<StructSchema> structs) {
		return transform(fields, structs, new HashSet<>());
	}
	
	private Set<FieldSchema> transform(Set<FieldSchema> fields, Set<StructSchema> structs, Set<String> visited) {
		Set<FieldSchema> transformedFields = fields.stream()
				.map(f -> transform(f, structs, visited))
				.collect(Collectors.toSet());
		
		return transformedFields.equals(fields) ? fields : transformedFields;
	}
	
	private FieldSchema transform(FieldSchema field, Set<StructSchema> structs, Set<String> visited) {
		FieldType type = field.getType();
		
		if(type instanceof ArrayType arrayType && arrayType.getSubType() instanceof StructReferenceType referenceType) {
			StructType structType = transform(referenceType, structs, visited);
			type = new ArrayType(structType);
		}else if(type instanceof StructReferenceType referenceType) {
			type = transform(referenceType, structs, visited);
		}
		
		if(field.getType().equals(type)) {
			return field;
		}
		
		return new FieldSchema(field.getName(), type, field.getProperties(), field.getConstraints());
	}
	
	private StructType transform(StructReferenceType reference, Set<StructSchema> structs, Set<String> visited) {
		String structName = reference.getStructName();
		
		StructSchema struct = structs.stream()
				.filter(st -> st.getName().equals(structName))
				.findFirst()
				.orElse(null);
		
		if(struct == null) {
			throwException("Struct '"+structName+"' not found");
		}
		
		if(visited.contains(structName)) {
			throwException("Struct '" + structName + "' contains a cyclic reference.");
		}else {
			visited.add(structName);
		}
		
		try {
			Set<FieldSchema> fields = transform(struct.getFields(), structs, visited);
			
			if(!fields.equals(struct.getFields())) {
				struct = new StructSchema(structName, fields);
			}
			
			return new StructType(struct);
		}finally {
			visited.remove(structName);
		}
	}
	
	private void throwException(String message) {
		ComponentValidationError error = new ComponentValidationError("Struct reference", message);
		throw new FullSchemaValidationException(Set.of(error));
	}
	
}

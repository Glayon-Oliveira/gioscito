package com.lmlasmo.gioscito.core.scheme.compiler.postprocess;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructReferenceType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;

class StructReferenceTransformer {

	public FullScheme transform(FullScheme scheme) {
		Set<CollectionScheme> collections = new HashSet<>();
		Set<StructScheme> structs = new HashSet<>();
		
		for(StructScheme struct: scheme.getStructs()) {
			Set<FieldScheme> fields = transform(struct.getFields(), scheme.getStructs());
			struct = new StructScheme(struct.getName(), fields);
			structs.add(struct);
		}
		
		for(CollectionScheme collection: scheme.getCollections()) {
			Set<FieldScheme> fields = transform(collection.getFields(), structs);
			collection = new CollectionScheme(collection.getName(), fields, collection.getAttributes());
			collections.add(collection);
		}
		
		return new FullScheme(collections, structs, scheme.getResources());
	}
	
	private Set<FieldScheme> transform(Set<FieldScheme> fields, Set<StructScheme> structs) {
		return transform(fields, structs, new HashSet<>());
	}
	
	private Set<FieldScheme> transform(Set<FieldScheme> fields, Set<StructScheme> structs, Set<String> visited) {
		Set<FieldScheme> transformedFields = fields.stream()
				.map(f -> transform(f, structs, visited))
				.collect(Collectors.toSet());
		
		return transformedFields.equals(fields) ? fields : transformedFields;
	}
	
	private FieldScheme transform(FieldScheme field, Set<StructScheme> structs, Set<String> visited) {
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
		
		return new FieldScheme(field.getName(), type, field.getProperties(), field.getConstraints());
	}
	
	private StructType transform(StructReferenceType reference, Set<StructScheme> structs, Set<String> visited) {
		String structName = reference.getStructName();
		
		StructScheme struct = structs.stream()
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
			Set<FieldScheme> fields = transform(struct.getFields(), structs, visited);
			
			if(!fields.equals(struct.getFields())) {
				struct = new StructScheme(structName, fields);
			}
			
			return new StructType(struct);
		}finally {
			visited.remove(structName);
		}
	}
	
	private void throwException(String message) {
		ComponentValidationError error = new ComponentValidationError("Struct reference", message);
		throw new FullSchemeValidationException(Set.of(error));
	}
	
}

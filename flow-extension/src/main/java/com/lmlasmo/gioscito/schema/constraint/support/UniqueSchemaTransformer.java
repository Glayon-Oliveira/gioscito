package com.lmlasmo.gioscito.schema.constraint.support;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.constraint.UniqueConstraint;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

public class UniqueSchemaTransformer implements ComponentTransformer {

	@Override
	public FullSchema transform(FullSchema schema) {
		Set<CollectionSchema> transformedCollections = new HashSet<>();
		Set<StructSchema> transformedStructs = new HashSet<>();
		
		for(CollectionSchema collection: schema.getCollections()) {
			Set<FieldSchema> normalizedFields = normalizeFieldPaths(collection.getFields());
			
			transformedCollections.add(new CollectionSchema(collection.getName(), normalizedFields, collection.getAttributes()));
		}
		
		for(StructSchema struct: schema.getStructs()) {
			Set<FieldSchema> normalizedFields = normalizeFieldPaths(struct.getFields());
			
			transformedStructs.add(new StructSchema(struct.getName(), normalizedFields));
		}
		
		return new FullSchema(transformedCollections, transformedStructs, schema.getResources());
	}
	
	private Set<FieldSchema> normalizeFieldPaths(Set<FieldSchema> fields) {
		return normalizeFieldPaths(fields, "");
	}
	
	private Set<FieldSchema> normalizeFieldPaths(Set<FieldSchema> fields, String prefix) {
		return fields.stream()
				.map(f -> normalizeFieldPath(f, prefix))
				.collect(Collectors.toSet());
	}
	
	private FieldSchema normalizeFieldPath(FieldSchema field, String prefix) {
		if(field.getType() instanceof ArrayType array && array.getSubType() instanceof StructType structType) {
			return normalizeFieldPath(field, structType.getStructSchema(), prefix);
		}else if(field.getType() instanceof StructType structType) {
			return normalizeFieldPath(field, structType.getStructSchema(), prefix);
		}
		
		UniqueConstraint unique = ExtractHelper.extractConstraint(field, UniqueConstraint.class)
				.orElse(null);
		
		if(unique == null) return field;
		
		unique = new UniqueConstraint(prefix+field.getName());
		
		Set<FieldConstraint> constraints = field.getConstraints()
				.stream()
				.filter(c -> !UniqueConstraint.class.isInstance(c))
				.collect(Collectors.toCollection(HashSet::new));
		
		constraints.add(unique);
		
		return new FieldSchema(field.getName(), field.getType(), field.getProperties(), constraints);
	}
	
	private FieldSchema normalizeFieldPath(FieldSchema field, StructSchema struct, String prefix) {
		prefix += field.getName()+".";
		
		Set<FieldSchema> normalizedFields = normalizeFieldPaths(struct.getFields(), prefix);
		struct = new StructSchema(struct.getName(), normalizedFields);
		
		FieldType normalizedType = field.getType();

		if (field.getType() instanceof StructType) {
		    normalizedType = new StructType(struct);
		}else if (field.getType() instanceof ArrayType) {
		    normalizedType = new ArrayType(new StructType(struct));
		}
		
		return new FieldSchema(field.getName(), normalizedType, field.getProperties(), field.getConstraints());
	} 
	
}
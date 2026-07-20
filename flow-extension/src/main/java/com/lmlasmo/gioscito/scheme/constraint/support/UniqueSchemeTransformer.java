package com.lmlasmo.gioscito.scheme.constraint.support;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.constraint.UniqueConstraint;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

public class UniqueSchemeTransformer implements ComponentTransformer {

	@Override
	public FullScheme transform(FullScheme scheme) {
		Set<CollectionScheme> transformedCollections = new HashSet<>();
		Set<StructScheme> transformedStructs = new HashSet<>();
		
		for(CollectionScheme collection: scheme.getCollections()) {
			Set<FieldScheme> normalizedFields = normalizeFieldPaths(collection.getFields());
			
			transformedCollections.add(new CollectionScheme(collection.getName(), normalizedFields, collection.getAttributes()));
		}
		
		for(StructScheme struct: scheme.getStructs()) {
			Set<FieldScheme> normalizedFields = normalizeFieldPaths(struct.getFields());
			
			transformedStructs.add(new StructScheme(struct.getName(), normalizedFields));
		}
		
		return new FullScheme(transformedCollections, transformedStructs, scheme.getResources());
	}
	
	private Set<FieldScheme> normalizeFieldPaths(Set<FieldScheme> fields) {
		return normalizeFieldPaths(fields, "");
	}
	
	private Set<FieldScheme> normalizeFieldPaths(Set<FieldScheme> fields, String prefix) {
		return fields.stream()
				.map(f -> normalizeFieldPath(f, prefix))
				.collect(Collectors.toSet());
	}
	
	private FieldScheme normalizeFieldPath(FieldScheme field, String prefix) {
		if(field.getType() instanceof ArrayType array && array.getSubType() instanceof StructType structType) {
			return normalizeFieldPath(field, structType.getStructScheme(), prefix);
		}else if(field.getType() instanceof StructType structType) {
			return normalizeFieldPath(field, structType.getStructScheme(), prefix);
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
		
		return new FieldScheme(field.getName(), field.getType(), field.getProperties(), constraints);
	}
	
	private FieldScheme normalizeFieldPath(FieldScheme field, StructScheme struct, String prefix) {
		prefix += field.getName()+".";
		
		Set<FieldScheme> normalizedFields = normalizeFieldPaths(struct.getFields(), prefix);
		struct = new StructScheme(struct.getName(), normalizedFields);
		
		FieldType normalizedType = field.getType();

		if (field.getType() instanceof StructType) {
		    normalizedType = new StructType(struct);
		}else if (field.getType() instanceof ArrayType) {
		    normalizedType = new ArrayType(new StructType(struct));
		}
		
		return new FieldScheme(field.getName(), normalizedType, field.getProperties(), field.getConstraints());
	} 
	
}
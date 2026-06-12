package com.lmlasmo.gioscito.schema.type.support;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaTransformer;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldProperty;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ArraySchemaTransformer implements FieldSchemaTransformer {

	@NonNull private ComponentTransformerRegistry registry;

	@Override
	public FullSchema transform(FullSchema schema) {
		Set<CollectionSchema> collections = new LinkedHashSet<>();
		Set<StructSchema> structs = new LinkedHashSet<>();
		
		for(CollectionSchema collectionEl: schema.getCollections()) {
			Set<FieldSchema> fields = transformFields(schema, collectionEl.getFields());
			
			CollectionSchema newCollection = new CollectionSchema(collectionEl.getName(), fields, collectionEl.getAttributes());
			collections.add(newCollection);
		}
		
		for(StructSchema structEl: schema.getStructs()) {
			Set<FieldSchema> fields = transformFields(schema, structEl.getFields());
			
			StructSchema newStruct = new StructSchema(structEl.getName(), fields);
			structs.add(newStruct);
		}
		
		return new FullSchema(
				Collections.unmodifiableSet(collections),
				Collections.unmodifiableSet(structs),
				schema.getResources()
			);
	}

	@Override
	public FieldSchema transform(FullSchema schema, FieldSchema fieldSchema) {
		if(fieldSchema.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldSchema pseudoField = new FieldSchema(
					fieldSchema.getName(),
					subType,
					fieldSchema.getProperties(),
					fieldSchema.getConstraints()
				);
			
			for(ComponentTransformer transformer: registry.getTransformers()) {
				if(transformer instanceof FieldSchemaTransformer fieldTransformer) {
					pseudoField = fieldTransformer.transform(schema, pseudoField);
				}
			}
			
			Set<FieldProperty> properties = Stream.concat(
					fieldSchema.getProperties().stream(),
					pseudoField.getProperties().stream()
				)
				.collect(Collectors.toUnmodifiableSet());
			
			Set<FieldConstraint> constraints = Stream.concat(
					fieldSchema.getConstraints().stream(),
					pseudoField.getConstraints().stream()
				)
				.collect(Collectors.toUnmodifiableSet());
			
			ArrayType array = new ArrayType(pseudoField.getType());
			
			return new FieldSchema(
					fieldSchema.getName(),
					array,
					properties,
					constraints
					);
		}
		
		return fieldSchema;
	}

	private Set<FieldSchema> transformFields(FullSchema fullSchema, Set<FieldSchema> fields) {
		Set<FieldSchema> transformedFields = new LinkedHashSet<>();
		
		for(FieldSchema fieldEl: fields) {
			if(fieldEl.getType() instanceof ArrayType) {
				FieldSchema newField = transform(fullSchema, fieldEl);
				transformedFields.add(newField);
			}else {
				transformedFields.add(fieldEl);
			}
		}
		
		return Collections.unmodifiableSet(transformedFields);
	}
	
}

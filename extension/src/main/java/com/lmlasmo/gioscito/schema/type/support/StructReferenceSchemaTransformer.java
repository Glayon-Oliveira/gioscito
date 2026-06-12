package com.lmlasmo.gioscito.schema.type.support;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaTransformer;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.type.StructReferenceType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class StructReferenceSchemaTransformer implements FieldSchemaTransformer {
	
	@NonNull private ComponentTransformerRegistry registry;

	@Override
	public FullSchema transform(FullSchema schema) {
		for(ComponentTransformer transformer: registry.getTransformers()) {
			if(transformer instanceof StructReferenceSchemaTransformer) {
				continue;
			}
			
			schema = transformer.transform(schema);
		}
		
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
		if(fieldSchema.getType() instanceof StructReferenceType referenceType) {
			String structName = referenceType.getStructName();
			
			StructSchema struct = schema.getStructs()
					.stream()
					.filter(s -> s.getName().equals(structName))
					.findFirst()
					.map(st -> transform(schema, st))
					.orElseThrow(() -> new RuntimeException("Struct '"+ structName +"' not found"));
			
			StructType structType = new StructType(struct);
			
			FieldSchema transformed = new FieldSchema(
					fieldSchema.getName(), 
					structType, 
					fieldSchema.getProperties(), 
					fieldSchema.getConstraints()
				);
			
			return transformed;
		}
		
		return fieldSchema;
	}
	
	private StructSchema transform(FullSchema fullSchema, StructSchema struct) {
		Set<FieldSchema> fields = new HashSet<>();
		
		for(FieldSchema field: struct.getFields()) {
			for(ComponentTransformer transformer: registry.getTransformers()) {
				if(transformer instanceof FieldSchemaTransformer fieldTransformer) {
					field = fieldTransformer.transform(fullSchema, field);
				}
			}
			
			fields.add(field);
		}
		
		return new StructSchema(struct.getName(), fields);
	}
	
	private Set<FieldSchema> transformFields(FullSchema fullSchema, Set<FieldSchema> fields) {
		Set<FieldSchema> transformedFields = new LinkedHashSet<>();
		
		for(FieldSchema fieldEl: fields) {
			if(fieldEl.getType() instanceof StructReferenceType) {
				FieldSchema newField = transform(fullSchema, fieldEl);
				transformedFields.add(newField);
			}else {
				transformedFields.add(fieldEl);
			}
		}
		
		return Collections.unmodifiableSet(transformedFields);
	}

}

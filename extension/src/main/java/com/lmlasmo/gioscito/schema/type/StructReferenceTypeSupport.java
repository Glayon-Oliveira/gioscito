package com.lmlasmo.gioscito.schema.type;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaTransformer;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaValidator;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StructReferenceTypeSupport {

	public static class TypeParser implements FieldTypeParser {
		
		@Override
		public boolean matcher(String key) {
			return key.startsWith("struct:");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			String structName = value.toString().replaceFirst("struct:", "").trim();
			
			if(structName.isBlank()) {
				return mountError("The struct name cannot be empty");
			}
			
			return new FieldTypeParserResult<>(new StructReferenceType(structName));
		}
		
		private FieldTypeParserResult<? extends FieldType> mountError(String message) {
			return ResultErrorHelper.mountTypeError("StructReference", message);
		}

	}
	
	
	
	public static class SchemaValidator implements FieldSchemaValidator {
		
		@Override
		public ComponentValidationResult validate(FullSchema fullSchema) {
			ComponentValidationResult collectionResult = fullSchema.getCollections()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.filter(f -> f.getType() instanceof StructReferenceType)
					.map(f -> validate(fullSchema, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			ComponentValidationResult structResult = fullSchema.getStructs()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.filter(f -> f.getType() instanceof StructReferenceType)
					.map(f -> validate(fullSchema, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			return collectionResult.merge(structResult);
		}

		@Override
		public ComponentValidationResult validate(FullSchema schema, FieldSchema fieldSchema) {
			if(fieldSchema.getType() instanceof StructReferenceType structType) {
				boolean existsReference = schema.getStructs()
						.stream()
						.map(StructSchema::getName)
						.anyMatch(structType.getStructName()::equals);
				
				if(!existsReference) {
					ComponentValidationError error = new ComponentValidationError(
							"Field '"+ fieldSchema.getName() +"'",
							"Struct '" + structType.getStructName() + "' not found"
							);
					
					return new ComponentValidationResult(Set.of(error));
				}
			}
			
			return ComponentValidationResult.ok();
		}
		
	}
	
	

	@RequiredArgsConstructor
	public static class SchemaTransformer implements FieldSchemaTransformer {
		
		@NonNull private ComponentTransformerRegistry registry;

		@Override
		public FullSchema transform(FullSchema schema) {
			for(ComponentTransformer transformer: registry.getTransformers()) {
				if(transformer instanceof SchemaTransformer) {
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
				
				for(ComponentTransformer transformer: registry.getTransformers()) {
					if(transformer instanceof SchemaTransformer) {
						continue;
					}
					
					if(transformer instanceof FieldSchemaTransformer fieldTransformer) {
						transformed = fieldTransformer.transform(schema, transformed);
					}
				}
				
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
	
}

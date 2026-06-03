package com.lmlasmo.gioscito.schema.type;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.schema.compiler.FieldTypeResolver;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaTransformer;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaValidator;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldProperty;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayTypeSupport {

	@RequiredArgsConstructor
	public static class TypeParser implements FieldTypeParser {
		
		private static final String REGEX = "^array:(.+)$";
		private static final Pattern PATTERN = Pattern.compile(REGEX);
		
		@NonNull private FieldParserRegistry registry;

		@Override
		public boolean matcher(String key) {
			return PATTERN.matcher(key.trim()).matches();
		}
		
		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			Matcher matcher = PATTERN.matcher(value.toString());
			
			String strSubType = (matcher.matches())
					? matcher.group(1)
					: null;
			
			if(strSubType == null || strSubType.isBlank()) {
				return mountError("The subtype cannot be empty");
			}
			
			if(matcher(strSubType)) {
				return mountError("The array type must has only one dimension");
			}
			
			FieldTypeParserResult<? extends FieldType> parserResult = new FieldTypeResolver(registry)
					.resolve(strSubType);
			
			if(parserResult.isFailure()) {
				return mountError("SubType '%s' show error".formatted(strSubType), parserResult.getError());
			}
			
			return new FieldTypeParserResult<>(new ArrayType(parserResult.getValue()));
		}
		
		private FieldTypeParserResult<? extends FieldType> mountError(String message) {
			return ResultErrorHelper.mountTypeError("Array", message);
		}
		
		private FieldTypeParserResult<? extends FieldType> mountError(String message, ComponentParserError subError) {
			return ResultErrorHelper.mountTypeError("Array", message, subError);
		}
		
	}
	
	@RequiredArgsConstructor
	public static class SchemaValidator implements FieldSchemaValidator {
		
		@NonNull private ComponentValidatorRegistry registry;

		@Override
		public ComponentValidationResult validate(FullSchema fullSchema) {
			ComponentValidationResult collectionResult = fullSchema.getCollections()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.filter(f -> f.getType() instanceof ArrayType)
					.map(f -> validate(fullSchema, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			ComponentValidationResult structResult = fullSchema.getStructs()
					.stream()
					.flatMap(t -> t.getFields().stream())
					.filter(f -> f.getType() instanceof ArrayType)
					.map(f -> validate(fullSchema, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			return collectionResult.merge(structResult);
		}

		@Override
		public ComponentValidationResult validate(FullSchema schema, FieldSchema fieldSchema) {
			if(fieldSchema.getType() instanceof ArrayType arrayType) {
				FieldSchema pseudeFieldSchema = new FieldSchema(
						fieldSchema.getName(),
						arrayType.getSubType(), 
						fieldSchema.getProperties(),
						fieldSchema.getConstraints()
					);
				
				ComponentValidationResult result = registry.getValidators().stream()
						.filter(FieldSchemaValidator.class::isInstance)
						.map(FieldSchemaValidator.class::cast)
						.map(v -> v.validate(schema, pseudeFieldSchema))
						.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
				
				if(result.isFailure()) {
					ComponentValidationError error = new ComponentValidationError(
							"Field '" + fieldSchema.getName() + "'",
							"Validation of subtype '" + arrayType.getSubType().getName() + " 'is failure"
						);
					
					return new ComponentValidationResult(Set.of(error))
							.merge(result);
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
					if(!(transformer instanceof SchemaTransformer) && 
							transformer instanceof FieldSchemaTransformer fieldTransformer) {
						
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
	
}

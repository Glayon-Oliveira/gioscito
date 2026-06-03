package com.lmlasmo.gioscito.scheme.type;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeTransformer;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeValidator;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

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
	
	
	
	public static class SchemeValidator implements FieldSchemeValidator {
		
		@Override
		public ComponentValidationResult validate(FullScheme fullScheme) {
			ComponentValidationResult collectionResult = fullScheme.getCollections()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.filter(f -> f.getType() instanceof StructReferenceType)
					.map(f -> validate(fullScheme, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			ComponentValidationResult structResult = fullScheme.getStructs()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.filter(f -> f.getType() instanceof StructReferenceType)
					.map(f -> validate(fullScheme, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			return collectionResult.merge(structResult);
		}

		@Override
		public ComponentValidationResult validate(FullScheme scheme, FieldScheme fieldScheme) {
			if(fieldScheme.getType() instanceof StructReferenceType structType) {
				boolean existsReference = scheme.getStructs()
						.stream()
						.map(StructScheme::getName)
						.anyMatch(structType.getStructName()::equals);
				
				if(!existsReference) {
					ComponentValidationError error = new ComponentValidationError(
							"Field '"+ fieldScheme.getName() +"'",
							"Struct '" + structType.getStructName() + "' not found"
							);
					
					return new ComponentValidationResult(Set.of(error));
				}
			}
			
			return ComponentValidationResult.ok();
		}
		
	}
	
	

	@RequiredArgsConstructor
	public static class SchemeTransformer implements FieldSchemeTransformer {
		
		@NonNull private ComponentTransformerRegistry registry;

		@Override
		public FullScheme transform(FullScheme scheme) {
			for(ComponentTransformer transformer: registry.getTransformers()) {
				if(transformer instanceof SchemeTransformer) {
					continue;
				}
				
				scheme = transformer.transform(scheme);
			}
			
			Set<CollectionScheme> collections = new LinkedHashSet<>();
			Set<StructScheme> structs = new LinkedHashSet<>();
			
			for(CollectionScheme collectionEl: scheme.getCollections()) {
				Set<FieldScheme> fields = transformFields(scheme, collectionEl.getFields());
				
				CollectionScheme newCollection = new CollectionScheme(collectionEl.getName(), fields, collectionEl.getAttributes());
				collections.add(newCollection);
			}
			
			for(StructScheme structEl: scheme.getStructs()) {
				Set<FieldScheme> fields = transformFields(scheme, structEl.getFields());
				
				StructScheme newStruct = new StructScheme(structEl.getName(), fields);
				structs.add(newStruct);
			}
			
			return new FullScheme(
					Collections.unmodifiableSet(collections),
					Collections.unmodifiableSet(structs),
					scheme.getResources()
				);
		}

		@Override
		public FieldScheme transform(FullScheme scheme, FieldScheme fieldScheme) {
			if(fieldScheme.getType() instanceof StructReferenceType referenceType) {
				String structName = referenceType.getStructName();
				
				StructScheme struct = scheme.getStructs()
						.stream()
						.filter(s -> s.getName().equals(structName))
						.findFirst()
						.map(st -> transform(scheme, st))
						.orElseThrow(() -> new RuntimeException("Struct '"+ structName +"' not found"));
				
				StructType structType = new StructType(struct);
				
				FieldScheme transformed = new FieldScheme(
						fieldScheme.getName(), 
						structType, 
						fieldScheme.getProperties(), 
						fieldScheme.getConstraints()
					);
				
				for(ComponentTransformer transformer: registry.getTransformers()) {
					if(transformer instanceof SchemeTransformer) {
						continue;
					}
					
					if(transformer instanceof FieldSchemeTransformer fieldTransformer) {
						transformed = fieldTransformer.transform(scheme, transformed);
					}
				}
				
				return transformed;
			}
			
			return fieldScheme;
		}
		
		private StructScheme transform(FullScheme fullScheme, StructScheme struct) {
			Set<FieldScheme> fields = new HashSet<>();
			
			for(FieldScheme field: struct.getFields()) {
				for(ComponentTransformer transformer: registry.getTransformers()) {
					if(transformer instanceof FieldSchemeTransformer fieldTransformer) {
						field = fieldTransformer.transform(fullScheme, field);
					}
				}
				
				fields.add(field);
			}
			
			return new StructScheme(struct.getName(), fields);
		}
		
		private Set<FieldScheme> transformFields(FullScheme fullScheme, Set<FieldScheme> fields) {
			Set<FieldScheme> transformedFields = new LinkedHashSet<>();
			
			for(FieldScheme fieldEl: fields) {
				if(fieldEl.getType() instanceof StructReferenceType) {
					FieldScheme newField = transform(fullScheme, fieldEl);
					transformedFields.add(newField);
				}else {
					transformedFields.add(fieldEl);
				}
			}
			
			return Collections.unmodifiableSet(transformedFields);
		}
		
	}
	
}

package com.lmlasmo.gioscito.scheme.type;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.scheme.compiler.FieldTypeResolver;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeTransformer;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeValidator;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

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
	public static class SchemeValidator implements FieldSchemeValidator {
		
		@NonNull private ComponentValidatorRegistry registry;

		@Override
		public ComponentValidationResult validate(FullScheme fullScheme) {
			ComponentValidationResult collectionResult = fullScheme.getCollections()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.filter(f -> f.getType() instanceof ArrayType)
					.map(f -> validate(fullScheme, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			ComponentValidationResult structResult = fullScheme.getStructs()
					.stream()
					.flatMap(t -> t.getFields().stream())
					.filter(f -> f.getType() instanceof ArrayType)
					.map(f -> validate(fullScheme, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			return collectionResult.merge(structResult);
		}

		@Override
		public ComponentValidationResult validate(FullScheme scheme, FieldScheme fieldScheme) {
			if(fieldScheme.getType() instanceof ArrayType arrayType) {
				FieldScheme pseudeFieldScheme = new FieldScheme(
						fieldScheme.getName(),
						arrayType.getSubType(), 
						fieldScheme.getProperties(),
						fieldScheme.getConstraints()
					);
				
				ComponentValidationResult result = registry.getValidators().stream()
						.filter(FieldSchemeValidator.class::isInstance)
						.map(FieldSchemeValidator.class::cast)
						.map(v -> v.validate(scheme, pseudeFieldScheme))
						.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
				
				if(result.isFailure()) {
					ComponentValidationError error = new ComponentValidationError(
							"Field '" + fieldScheme.getName() + "'",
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
	public static class SchemeTransformer implements FieldSchemeTransformer {

		@NonNull private ComponentTransformerRegistry registry;

		@Override
		public FullScheme transform(FullScheme scheme) {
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
			if(fieldScheme.getType() instanceof ArrayType arrayType) {
				FieldType subType = arrayType.getSubType();
				
				FieldScheme pseudoField = new FieldScheme(
						fieldScheme.getName(),
						subType,
						fieldScheme.getProperties(),
						fieldScheme.getConstraints()
					);
				
				for(ComponentTransformer transformer: registry.getTransformers()) {
					if(!(transformer instanceof SchemeTransformer) && 
							transformer instanceof FieldSchemeTransformer fieldTransformer) {
						
						pseudoField = fieldTransformer.transform(scheme, pseudoField);
					}
				}
				
				Set<FieldProperty> properties = Stream.concat(
						fieldScheme.getProperties().stream(),
						pseudoField.getProperties().stream()
					)
					.collect(Collectors.toUnmodifiableSet());
				
				Set<FieldConstraint> constraints = Stream.concat(
						fieldScheme.getConstraints().stream(),
						pseudoField.getConstraints().stream()
					)
					.collect(Collectors.toUnmodifiableSet());
				
				ArrayType array = new ArrayType(pseudoField.getType());
				
				return new FieldScheme(
						fieldScheme.getName(),
						array,
						properties,
						constraints
						);
			}
			
			return fieldScheme;
		}

		private Set<FieldScheme> transformFields(FullScheme fullScheme, Set<FieldScheme> fields) {
			Set<FieldScheme> transformedFields = new LinkedHashSet<>();
			
			for(FieldScheme fieldEl: fields) {
				if(fieldEl.getType() instanceof ArrayType) {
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

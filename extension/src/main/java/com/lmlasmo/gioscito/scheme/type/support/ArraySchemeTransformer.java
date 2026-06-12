package com.lmlasmo.gioscito.scheme.type.support;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeTransformer;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ArraySchemeTransformer implements FieldSchemeTransformer {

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
				if(transformer instanceof FieldSchemeTransformer fieldTransformer) {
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

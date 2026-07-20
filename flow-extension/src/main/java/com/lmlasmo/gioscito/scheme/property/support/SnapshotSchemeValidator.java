package com.lmlasmo.gioscito.scheme.property.support;

import static com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult.fail;
import static com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult.ok;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeValidator;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructReferenceType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.property.SnapshotProperty;
import com.lmlasmo.gioscito.scheme.property.SnapshotProperty.AliasPair;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

public class SnapshotSchemeValidator implements FieldSchemeValidator {

	@Override
	public ComponentValidationResult validate(FullScheme scheme) {
		return scheme.getCollections()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.map(f -> validate(scheme, f))
				.reduce(ok(), ComponentValidationResult::merge);
	}

	@Override
	public ComponentValidationResult validate(FullScheme scheme, FieldScheme fieldScheme) {
		SnapshotProperty snapshot = ExtractHelper.extractProperty(fieldScheme, SnapshotProperty.class)
				.orElse(null);
		
		if(snapshot == null) return ok();
		
		CollectionReferenceType referenceType = (fieldScheme.getType() instanceof ArrayType arrayType)
				? (CollectionReferenceType) arrayType.getSubType()
				: (CollectionReferenceType) fieldScheme.getType();
		
		CollectionScheme collectionRoot = findCollectionRoot(scheme.getCollections(), fieldScheme);
		
		CollectionScheme collection = scheme.getCollections()
				.stream()
				.filter(c -> c.getName().equals(referenceType.getCollectionName()))
				.findFirst()
				.orElse(null);
		
		if(collection == null) return ok();
		
		ComponentValidationResult pathResult = snapshot.getAliasPairs()
				.stream()
				.map(ap -> existsOrigin(ap.getOrigin(), scheme, collection))
				.reduce(ok(), ComponentValidationResult::merge);
		
		if(pathResult.isFailure()) {
			return pathResult;
		}
		
		return hasAliasConflit(snapshot, collectionRoot);
	}
	
	private ComponentValidationResult existsOrigin(String origin, FullScheme scheme, CollectionScheme collection) {
		String[] parts = origin.split("\\.");
		
		return existsOrigin(
				parts, 0, scheme, collection.getFields(),
				"Field '%s' not found in '' collection".formatted(parts[0], collection.getName())
				);
	}
	
	private ComponentValidationResult existsOrigin(String[] originParts, int index, FullScheme scheme, StructScheme struct) {
		return existsOrigin(
				originParts, index, scheme, struct.getFields(),
				"Field '%s' not found in '' struct".formatted(originParts[index], struct.getName())
				);
	}
	
	private ComponentValidationResult existsOrigin(String[] originParts, int index, FullScheme scheme, StructReferenceType structReferenceType) {
		StructScheme struct = scheme.getStructs()
				.stream()
				.filter(st -> st.getName().equals(structReferenceType.getStructName()))
				.findFirst()
				.orElse(null);
		
		if(struct == null) return ok();
		
		return existsOrigin(originParts, index, scheme, struct);
	}
	
	private ComponentValidationResult existsOrigin(String[] originParts, int index, FullScheme scheme, ArrayType arrayType) {
		FieldType subtype = arrayType.getSubType();
		
		if(subtype instanceof StructType structType) {
			return existsOrigin(originParts, ++index, scheme, structType.getStructScheme());
		}else if (subtype instanceof StructReferenceType structReferenceType){
			return existsOrigin(originParts, ++index, scheme, structReferenceType);
		}else {
			return fail(new ComponentValidationError(
					"Snapshot",
					"The subtype of '%s' field must be a struct for this path".formatted(originParts[index])
					));
		}
	}
	
	private ComponentValidationResult existsOrigin(String[] originParts, int index, FullScheme scheme, Set<FieldScheme> fields,
			String errorMessage) {
		
		String part = originParts[index];
		
		FieldScheme field = fields.stream()
				.filter(f -> f.getName().equals(part))
				.findFirst()
				.orElse(null);
		
		if(field == null) {
			return fail(new ComponentValidationError(
					"Snapshot",
					errorMessage
					));
		}
		
		if(originParts.length-1 == index) return ok();
		
		if(field.getType() instanceof StructType structType) {
			return existsOrigin(originParts, ++index, scheme, structType.getStructScheme());
		}else if(field.getType() instanceof StructReferenceType structReferenceType) {
			return existsOrigin(originParts, ++index, scheme, structReferenceType);
		}else if(field.getType() instanceof ArrayType arrayType) {
			existsOrigin(originParts, index, scheme, arrayType);
		}
		
		return ok();
	}
	
	private ComponentValidationResult hasAliasConflit(SnapshotProperty target, CollectionScheme root) {
		Set<SnapshotProperty> snapshots = root.getFields().stream()
				.filter(f -> ExtractHelper
						.extractProperty(f, SnapshotProperty.class)
						.filter(s -> !s.equals(target))
						.isPresent()
						)
				.map(f -> ExtractHelper.extractProperty(f, SnapshotProperty.class).get())
				.collect(Collectors.toSet());
		
		ComponentValidationResult result = ok();
		
		for(AliasPair pair: target.getAliasPairs()) {
			for(SnapshotProperty item: snapshots) {
				
				boolean hasConflit = item.getAliasPairs()
						.stream()
						.map(AliasPair::getAlias)
						.anyMatch(a -> {
							String firstPart = a.split("\\.", 2)[0];
							
							return pair.getAlias().startsWith(firstPart);
						});
				
				if(hasConflit) {
					result.merge(fail(
						new ComponentValidationError(
							"Snapshot, alias: " + pair.getAlias(),
							"Only a snapshot can create the same field"
							)
						));
				}
			}
		}
		
		return result;
	}

	
	private CollectionScheme findCollectionRoot(Set<CollectionScheme> collections, FieldScheme fieldScheme) {
		return collections.stream()
				.filter(c -> {
					return c.getFields()
							.stream()
							.anyMatch(f -> {
								FieldType type = f.getType();
								
								while(type instanceof ArrayType arrayType && !fieldScheme.getType().equals(arrayType)) {
									type = arrayType.getSubType();
								}
								
								FieldScheme fake1 = new FieldScheme(
										f.getName(),
										type,
										f.getProperties(),
										f.getConstraints()
										);
								
								return fake1.equals(fieldScheme);
							});
				})
				.findFirst()
				.orElse(null);
	}
	
}
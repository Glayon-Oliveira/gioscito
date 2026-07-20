package com.lmlasmo.gioscito.schema.property.support;

import static com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult.fail;
import static com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult.ok;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaValidator;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.StructReferenceType;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.property.SnapshotProperty;
import com.lmlasmo.gioscito.schema.property.SnapshotProperty.AliasPair;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

public class SnapshotSchemaValidator implements FieldSchemaValidator {

	@Override
	public ComponentValidationResult validate(FullSchema schema) {
		return schema.getCollections()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.map(f -> validate(schema, f))
				.reduce(ok(), ComponentValidationResult::merge);
	}

	@Override
	public ComponentValidationResult validate(FullSchema schema, FieldSchema fieldSchema) {
		SnapshotProperty snapshot = ExtractHelper.extractProperty(fieldSchema, SnapshotProperty.class)
				.orElse(null);
		
		if(snapshot == null) return ok();
		
		CollectionReferenceType referenceType = (fieldSchema.getType() instanceof ArrayType arrayType)
				? (CollectionReferenceType) arrayType.getSubType()
				: (CollectionReferenceType) fieldSchema.getType();
		
		CollectionSchema collectionRoot = findCollectionRoot(schema.getCollections(), fieldSchema);
		
		CollectionSchema collection = schema.getCollections()
				.stream()
				.filter(c -> c.getName().equals(referenceType.getCollectionName()))
				.findFirst()
				.orElse(null);
		
		if(collection == null) return ok();
		
		ComponentValidationResult pathResult = snapshot.getAliasPairs()
				.stream()
				.map(ap -> existsOrigin(ap.getOrigin(), schema, collection))
				.reduce(ok(), ComponentValidationResult::merge);
		
		if(pathResult.isFailure()) {
			return pathResult;
		}
		
		return hasAliasConflit(snapshot, collectionRoot);
	}
	
	private ComponentValidationResult existsOrigin(String origin, FullSchema schema, CollectionSchema collection) {
		String[] parts = origin.split("\\.");
		
		return existsOrigin(
				parts, 0, schema, collection.getFields(),
				"Field '%s' not found in '' collection".formatted(parts[0], collection.getName())
				);
	}
	
	private ComponentValidationResult existsOrigin(String[] originParts, int index, FullSchema schema, StructSchema struct) {
		return existsOrigin(
				originParts, index, schema, struct.getFields(),
				"Field '%s' not found in '' struct".formatted(originParts[index], struct.getName())
				);
	}
	
	private ComponentValidationResult existsOrigin(String[] originParts, int index, FullSchema schema, StructReferenceType structReferenceType) {
		StructSchema struct = schema.getStructs()
				.stream()
				.filter(st -> st.getName().equals(structReferenceType.getStructName()))
				.findFirst()
				.orElse(null);
		
		if(struct == null) return ok();
		
		return existsOrigin(originParts, index, schema, struct);
	}
	
	private ComponentValidationResult existsOrigin(String[] originParts, int index, FullSchema schema, ArrayType arrayType) {
		FieldType subtype = arrayType.getSubType();
		
		if(subtype instanceof StructType structType) {
			return existsOrigin(originParts, ++index, schema, structType.getStructSchema());
		}else if (subtype instanceof StructReferenceType structReferenceType){
			return existsOrigin(originParts, ++index, schema, structReferenceType);
		}else {
			return fail(new ComponentValidationError(
					"Snapshot",
					"The subtype of '%s' field must be a struct for this path".formatted(originParts[index])
					));
		}
	}
	
	private ComponentValidationResult existsOrigin(String[] originParts, int index, FullSchema schema, Set<FieldSchema> fields,
			String errorMessage) {
		
		String part = originParts[index];
		
		FieldSchema field = fields.stream()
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
			return existsOrigin(originParts, ++index, schema, structType.getStructSchema());
		}else if(field.getType() instanceof StructReferenceType structReferenceType) {
			return existsOrigin(originParts, ++index, schema, structReferenceType);
		}else if(field.getType() instanceof ArrayType arrayType) {
			existsOrigin(originParts, index, schema, arrayType);
		}
		
		return ok();
	}
	
	private ComponentValidationResult hasAliasConflit(SnapshotProperty target, CollectionSchema root) {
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

	
	private CollectionSchema findCollectionRoot(Set<CollectionSchema> collections, FieldSchema fieldSchema) {
		return collections.stream()
				.filter(c -> {
					return c.getFields()
							.stream()
							.anyMatch(f -> {
								FieldType type = f.getType();
								
								while(type instanceof ArrayType arrayType && !fieldSchema.getType().equals(arrayType)) {
									type = arrayType.getSubType();
								}
								
								FieldSchema fake1 = new FieldSchema(
										f.getName(),
										type,
										f.getProperties(),
										f.getConstraints()
										);
								
								return fake1.equals(fieldSchema);
							});
				})
				.findFirst()
				.orElse(null);
	}
	
}
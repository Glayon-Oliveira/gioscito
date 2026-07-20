package com.lmlasmo.gioscito.scheme.property.support;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.scheme.property.SnapshotProperty;
import com.lmlasmo.gioscito.scheme.property.SnapshotProperty.AliasPair;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SnapshotInputInteceptorFactory implements InputInteceptorFactory {
	
	@NonNull private CRUDRepository repository;

	@Getter
	@RequiredArgsConstructor
	static final class FieldReference {
		
		@NonNull private String name;
		@NonNull private String collection;
		@NonNull private Set<AliasPair> aliasPairs;
		
	}

	@Override
	public InputInteceptor create(CollectionScheme collection) {
		List<FieldReference> references = new ArrayList<>();
		
		for(FieldScheme field: collection.getFields()) {
			SnapshotProperty snapshot = ExtractHelper.extractProperty(field, SnapshotProperty.class)
					.orElse(null);
			
			if(snapshot == null) continue;
			
			String fieldName = field.getName();
			Set<AliasPair> aliasPairs = snapshot.getAliasPairs();
			
			FieldType type = field.getType();
			
			if(type instanceof ArrayType arrayType) {
				type = arrayType.getSubType();
			}
			
			if(type instanceof CollectionReferenceType referenceType) {
				String collectionName = referenceType.getCollectionName();
				
				FieldReference reference = new FieldReference(fieldName, collectionName, aliasPairs);
				references.add(reference);
			}
		}
		
		return new SnapshotInputInteceptor(references, repository);
	}

	@Override
	public boolean supports(CollectionScheme collection, CRUDOperationType type) {
		return Set.of(CRUDOperationType.CREATE, CRUDOperationType.UPDATE).contains(type)
				&& collection.getFields()
						.stream()
						.anyMatch(f -> ExtractHelper.extractProperty(f, SnapshotProperty.class).isPresent());
	}
	
}
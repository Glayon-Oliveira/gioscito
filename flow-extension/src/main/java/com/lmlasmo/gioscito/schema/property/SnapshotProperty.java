package com.lmlasmo.gioscito.schema.property;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldProperty;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class SnapshotProperty implements FieldProperty {

	private final String name = "snapshot";
	
	@NonNull private Set<AliasPair> aliasPairs;
	
	@Getter
	@EqualsAndHashCode
	@RequiredArgsConstructor
	public static final class AliasPair {
		
		@NonNull private String origin;
		@NonNull private String alias;
		
	}
	
}

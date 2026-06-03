package com.lmlasmo.gioscito.scheme.type;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.model.FieldType;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class EnumType implements FieldType {

	private final String name = "enum";
	@NonNull private Set<String> values;
	
	public EnumType(String... values) {
		this(Set.of(values));
	}
	
}

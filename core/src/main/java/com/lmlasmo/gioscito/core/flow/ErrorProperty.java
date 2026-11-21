package com.lmlasmo.gioscito.core.flow;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@RequiredArgsConstructor
public final class ErrorProperty {
	
	@EqualsAndHashCode.Include
	@NonNull
	private String name;
	
	@NonNull
	private Object value;
	
}

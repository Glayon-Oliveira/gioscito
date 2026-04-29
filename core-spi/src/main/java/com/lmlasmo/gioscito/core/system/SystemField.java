package com.lmlasmo.gioscito.core.system;

import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public abstract class SystemField {
	
	@EqualsAndHashCode.Include
	public abstract String getName();
	
	public abstract Object parse(Object parser);
	
}

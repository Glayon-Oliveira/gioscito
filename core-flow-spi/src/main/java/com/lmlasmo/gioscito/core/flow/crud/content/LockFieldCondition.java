package com.lmlasmo.gioscito.core.flow.crud.content;

public interface LockFieldCondition {
	
	public String getName();

	public boolean allow(String field);
	
}

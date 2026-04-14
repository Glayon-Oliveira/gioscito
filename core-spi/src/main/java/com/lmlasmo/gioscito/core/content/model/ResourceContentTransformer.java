package com.lmlasmo.gioscito.core.content.model;

import java.util.Map;

public interface ResourceContentTransformer {

	public Map<String, Object> transform(Map<String, Object> content);
	
}

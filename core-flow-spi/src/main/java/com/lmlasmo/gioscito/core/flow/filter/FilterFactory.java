package com.lmlasmo.gioscito.core.flow.filter;

import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;

public interface FilterFactory {

	Filter create(CollectionSchema collection);
	
	boolean supports(CollectionSchema collection);
	
}

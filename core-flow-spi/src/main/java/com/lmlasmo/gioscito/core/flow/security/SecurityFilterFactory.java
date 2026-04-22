package com.lmlasmo.gioscito.core.flow.security;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

public interface SecurityFilterFactory {

	SecurityFilter create(CollectionScheme collection);
	
	boolean supports(CollectionScheme collection);
	
}

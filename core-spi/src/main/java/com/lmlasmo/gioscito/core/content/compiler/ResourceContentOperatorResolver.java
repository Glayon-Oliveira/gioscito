package com.lmlasmo.gioscito.core.content.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.compiler.factory.ResourceContentOperatorRegistry;
import com.lmlasmo.gioscito.core.content.model.ResourceContentTransformer;
import com.lmlasmo.gioscito.core.content.model.ResourceContentValidator;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public class ResourceContentOperatorResolver {

	private ResourceContentOperatorRegistry registry;
		
	public ResourceContentOperatorResolver(ResourceContentOperatorRegistry registry) {
		if(registry == null) throw new NullPointerException("registry must be not null");
		
		if(!registry.isClosed()) throw new IllegalStateException("The registry must is closed");
		
		this.registry = registry;
	}
	
	public Set<ResourceContentValidator> resolveValidators(FullScheme fullScheme, CollectionScheme collectionScheme) {
		return registry.getValidators().stream()
				.filter(f -> f.supports(fullScheme, collectionScheme))
				.map(f -> f.create(fullScheme, collectionScheme))
				.collect(Collectors.toSet()); 
	}
	
	public Set<ResourceContentTransformer> resolveTransformers(FullScheme fullScheme, CollectionScheme collectionScheme) {
		return registry.getTransformers().stream()
				.filter(f -> f.supports(fullScheme, collectionScheme))
				.map(f -> f.create(fullScheme, collectionScheme))
				.collect(Collectors.toSet()); 
	}
	
}

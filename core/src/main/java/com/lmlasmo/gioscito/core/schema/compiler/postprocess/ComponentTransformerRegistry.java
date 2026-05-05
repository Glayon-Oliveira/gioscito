package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class ComponentTransformerRegistry extends CloseableRegistry {
	
	private LinkedHashSet<ComponentTransformer> originalTransformers = new LinkedHashSet<>();

	@Getter
	private Set<ComponentTransformer> transformers = Collections.unmodifiableSet(originalTransformers);
	
	public ComponentTransformerRegistry withDefault() {
		ServiceLoader.load(ComponentTransformerRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public ComponentTransformerRegistry add(ComponentTransformer transformer) {
		super.add(transformer, this.originalTransformers);
		return this;
	}
	
	public ComponentTransformerRegistry addBefore(ComponentTransformer transformer, Class<? extends ComponentTransformer> target) {
		super.addBefore(transformer, target, this.originalTransformers);		
        return this;
    }

    public ComponentTransformerRegistry addAfter(ComponentTransformer transformer, Class<? extends ComponentTransformer> target) {
    	super.addAfter(transformer, target, this.originalTransformers);
        return this;
    }
    
    public ComponentTransformerRegistry remove(Class<ComponentTransformer> clazz) {
    	super.remove(clazz, originalTransformers);
    	return this;
    }
	
}

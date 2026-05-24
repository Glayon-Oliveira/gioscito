package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class ComponentTransformerRegistry extends CloseableRegistry {
	
	public Set<ComponentTransformer> getTransformers() {
		return super.get(ComponentTransformer.class);
	}
	
	public ComponentTransformerRegistry withDefault() {
		ServiceLoader.load(ComponentTransformerRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public ComponentTransformerRegistry add(ComponentTransformer transformer) {
		super.add(transformer, ComponentTransformer.class);
		return this;
	}
	
	public ComponentTransformerRegistry addBefore(ComponentTransformer transformer, Class<? extends ComponentTransformer> target) {
		super.addBefore(transformer, target, ComponentTransformer.class);		
        return this;
    }

    public ComponentTransformerRegistry addAfter(ComponentTransformer transformer, Class<? extends ComponentTransformer> target) {
    	super.addAfter(transformer, target, ComponentTransformer.class);
        return this;
    }
    
    public ComponentTransformerRegistry remove(Class<ComponentTransformer> clazz) {
    	super.remove(clazz, ComponentTransformer.class);
    	return this;
    }
	
}

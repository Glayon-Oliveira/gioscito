package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class ComponentValidatorRegistry extends CloseableRegistry {
	
	public Set<ComponentValidator> getValidators() {
		return super.get(ComponentValidator.class);
	}
	
	public ComponentValidatorRegistry withDefault() {
		ServiceLoader.load(ComponentValidatorRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public ComponentValidatorRegistry add(ComponentValidator validator) {
		super.add(validator, ComponentValidator.class);
		return this;
	}
	
	public ComponentValidatorRegistry addBefore(ComponentValidator validator, Class<? extends ComponentValidator> target) {
		super.addBefore(validator, target, ComponentValidator.class);
        return this;
    }

    public ComponentValidatorRegistry addAfter(ComponentValidator validator, Class<? extends ComponentValidator> target) {
    	super.addAfter(validator, target, ComponentValidator.class);
		
        return this;
    }
    
    public ComponentValidatorRegistry remove(Class<ComponentValidator> clazz) {
    	super.remove(clazz, ComponentValidator.class);
    	
    	return this;
    }
	
}

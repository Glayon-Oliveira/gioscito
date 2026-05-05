package com.lmlasmo.gioscito.core.scheme.compiler.postprocess;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class ComponentValidatorRegistry extends CloseableRegistry {
	
	private LinkedHashSet<ComponentValidator> originalValidators = new LinkedHashSet<>();

	@Getter
	private Set<ComponentValidator> validators = Collections.unmodifiableSet(originalValidators);
	
	public ComponentValidatorRegistry withDefault() {
		ServiceLoader.load(ComponentValidatorRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public ComponentValidatorRegistry add(ComponentValidator validator) {
		super.add(validator, this.originalValidators);
		return this;
	}
	
	public ComponentValidatorRegistry addBefore(ComponentValidator validator, Class<? extends ComponentValidator> target) {
		super.addBefore(validator, target, this.originalValidators);
        return this;
    }

    public ComponentValidatorRegistry addAfter(ComponentValidator validator, Class<? extends ComponentValidator> target) {
    	super.addAfter(validator, target, this.originalValidators);
		
        return this;
    }
    
    public ComponentValidatorRegistry remove(Class<ComponentValidator> clazz) {
    	super.remove(clazz, originalValidators);
    	
    	return this;
    }
	
}

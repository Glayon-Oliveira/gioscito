package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class DefaultPropertyOptionValidatorRegistry extends CloseableRegistry {

	public Set<DefaultPropertyOptionValidator> getValidators() {
		return super.get(DefaultPropertyOptionValidator.class);
	}
	
	public DefaultPropertyOptionValidatorRegistry add(DefaultPropertyOptionValidator validator) {
		super.add(validator, DefaultPropertyOptionValidator.class);
		return this;
	}
	
}

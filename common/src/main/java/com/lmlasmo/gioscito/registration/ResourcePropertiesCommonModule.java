package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ResourceComponentParserRegistration;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;

@AutoService({
	ResourceComponentParserRegistration.class,
	ComponentTransformerRegistration.class,
	ComponentValidatorRegistration.class,
})
public class ResourcePropertiesCommonModule extends AbstractRegistration implements ResourceComponentParserRegistration, 
	ComponentTransformerRegistration, ComponentValidatorRegistration {
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				ResourceComponentParserRegistration.super.requires(),
				ComponentTransformerRegistration.super.requires(),
				ComponentValidatorRegistration.super.requires()
				);
	}


	@Override
	public void register() {
		getAndExecute(ResourceComponentParserRegistry.class, this::register);
		getAndExecute(ComponentTransformerRegistry.class, this::register);
		getAndExecute(ComponentValidatorRegistry.class, this::register);
	}

	protected void register(ResourceComponentParserRegistry registry) {
		if(registry == null) return;
	}
	
	protected void register(ComponentValidatorRegistry registry) {
		if(registry == null) return;
	}

	protected void register(ComponentTransformerRegistry registry) {
		if(registry == null) return;
	}

}

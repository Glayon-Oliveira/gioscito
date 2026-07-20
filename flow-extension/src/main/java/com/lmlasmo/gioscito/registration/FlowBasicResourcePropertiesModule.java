package com.lmlasmo.gioscito.registration;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ResourceComponentParserRegistration;

@AutoService({
	ResourceComponentParserRegistration.class,
	ComponentTransformerRegistration.class,
	ComponentValidatorRegistration.class,
})
public class FlowBasicResourcePropertiesModule extends BasicResourcePropertiesModule {
	
	@Override
	protected void register(ResourceComponentParserRegistry registry) {
		super.register(registry);
	}

	@Override
	protected void register(ComponentValidatorRegistry registry) {
		super.register(registry);
	}
	
	@Override
	protected void register(ComponentTransformerRegistry registry) {
		super.register(registry);
	}
	
}

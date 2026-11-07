package com.lmlasmo.gioscito.registration;

import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionValidatorRegistry;

public class FlowDefaultPropertyModule extends DefaultPropertyModule {
	
	@Override
	protected void register(FieldParserRegistry fieldRegistry, DefaultPropertyOptionParserRegistry optionRegistry) {
		super.register(fieldRegistry, optionRegistry);
	}
	
	@Override
	protected void register(DefaultPropertyOptionParserRegistry registry) {
		super.register(registry);
	}
	
	@Override
	protected void register(ComponentValidatorRegistry registry) {
		super.register(registry);
	}
	
	@Override
	protected void register(DefaultPropertyOptionValidatorRegistry registry) {
		super.register(registry);
	}
	
	@Override
	protected void register(FieldContentTransformerFactoryRegistry registry) {
		super.register(registry);
	}
	
}

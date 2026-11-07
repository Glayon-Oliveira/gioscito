package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentTransformerRegistration;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.schema.property.DinstintPropertySupport;

@AutoService({
	FieldParserRegistration.class,
	ComponentValidatorRegistration.class,
	ComponentTransformerRegistration.class,
	FieldContentValidatorRegistration.class,
	FieldContentTransformerRegistration.class
})
public class BasicFieldPropertiesModule extends AbstractRegistration implements FieldParserRegistration, 
		ComponentTransformerRegistration, ComponentValidatorRegistration, FieldContentValidatorRegistration,
		FieldContentTransformerRegistration {
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				FieldParserRegistration.super.requires(),
				ComponentTransformerRegistration.super.requires(),
				ComponentValidatorRegistration.super.requires(),
				FieldContentValidatorRegistration.super.requires(),
				FieldContentTransformerRegistration.super.requires()
				);
	}
	
	@Override
	public void register() {
		getAndExecute(FieldParserRegistry.class, this::register);
		getAndExecute(ComponentValidatorRegistry.class, this::register);
		getAndExecute(ComponentTransformerRegistry.class, this::register);
		getAndExecute(FieldContentValidatorFactoryRegistry.class, this::register);
		getAndExecute(FieldContentTransformerFactoryRegistry.class, this::register);
	}
	
	protected void register(FieldParserRegistry registry) {
		registry.addProperty(DinstintPropertySupport.propertyParser());
	}
	
	protected void register(ComponentValidatorRegistry registry) {}

	protected void register(ComponentTransformerRegistry registry) {}

	protected void register(FieldContentValidatorFactoryRegistry registry) {}

	protected void register(FieldContentTransformerFactoryRegistry registry) {
		registry.addProperty(DinstintPropertySupport.contentTransformerFactory());
	}

}

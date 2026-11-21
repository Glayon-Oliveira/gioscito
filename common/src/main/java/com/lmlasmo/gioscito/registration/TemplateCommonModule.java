package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.flow.PipeStepExecutorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.registration.PipeStepExecutorRegistration;
import com.lmlasmo.gioscito.core.flow.registration.TemplateRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.StepTemplateRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ResourceComponentParserRegistration;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.schema.resource.support.CRUDResourceParser;
import com.lmlasmo.gioscito.schema.resource.support.CRUDResourceTransformer;
import com.lmlasmo.gioscito.schema.resource.support.CRUDResourceValidator;
import com.lmlasmo.gioscito.schema.template.CRUDStepExecutorFactory;
import com.lmlasmo.gioscito.schema.template.CRUDTemplate;
import com.lmlasmo.gioscito.schema.template.StatusExecutorStepFactory;
import com.lmlasmo.gioscito.schema.template.StatusTemplate;

@AutoService({
	ResourceComponentParserRegistration.class,
	ComponentValidatorRegistration.class,
	ComponentTransformerRegistration.class,
	TemplateRegistration.class,
	PipeStepExecutorRegistration.class
})
public class TemplateCommonModule extends AbstractRegistration implements ResourceComponentParserRegistration,
	ComponentValidatorRegistration, ComponentTransformerRegistration, TemplateRegistration,
	PipeStepExecutorRegistration {
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				ComponentValidatorRegistration.super.requires(),
				ComponentTransformerRegistration.super.requires(),
				ResourceComponentParserRegistration.super.requires(),
				TemplateRegistration.super.requires(),
				PipeStepExecutorRegistration.super.requires()
				);
	}


	@Override
	public void register() {
		getAndExecute(ResourceComponentParserRegistry.class, this::register);
		getAndExecute(ComponentValidatorRegistry.class, this::register);
		getAndExecute(ComponentTransformerRegistry.class, this::register);		
		getAndExecute(StepTemplateRegistry.class, this::register);
		getAndExecute(PipeStepExecutorFactoryRegistry.class, this::register);
	}
	
	protected void register(ComponentValidatorRegistry registry) {
		registry.add(new CRUDResourceValidator());
	}
	
	protected void register(ComponentTransformerRegistry registry) {
		registry.add(new CRUDResourceTransformer());
	}
	
	protected void register(ResourceComponentParserRegistry registry) {
		registry.add(new CRUDResourceParser());
	}

	protected void register(StepTemplateRegistry registry) {
		registry.addTemplate(new CRUDTemplate())
		.addTemplate(new StatusTemplate());
	}
	
	protected void register(PipeStepExecutorFactoryRegistry registry) {
		registry.addFactory(new CRUDStepExecutorFactory())
		.addFactory(new StatusExecutorStepFactory());
	}

}

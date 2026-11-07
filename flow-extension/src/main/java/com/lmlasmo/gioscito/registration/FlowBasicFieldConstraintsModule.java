package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.registration.DataValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.schema.constraint.support.UniqueConstraintParser;
import com.lmlasmo.gioscito.schema.constraint.support.UniqueDataValidatorFactory;
import com.lmlasmo.gioscito.schema.constraint.support.UniqueSchemaTransformer;

@AutoService({
	FieldParserRegistration.class,
	ComponentValidatorRegistration.class,
	FieldContentValidatorRegistration.class,
	ComponentTransformerRegistration.class,
	DataValidatorRegistration.class
})
public class FlowBasicFieldConstraintsModule extends BasicFieldConstraintsModule
	implements ComponentTransformerRegistration, DataValidatorRegistration {
	
	public FlowBasicFieldConstraintsModule() {
		setDenyNull(Set.of(CRUDRepository.class));
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				super.requires(),
				ComponentTransformerRegistration.super.requires(),
				DataValidatorRegistration.super.requires()
				);
	}
	
	@Override
	public void register() {
		super.register();
		
		CRUDRepository repository = get(CRUDRepository.class);
		
		getAndExecute(ComponentTransformerRegistry.class, r -> register(r));
		getAndExecute(DataValidatorFactoryRegistry.class, r -> register(r, repository));
	}
	
	@Override
	protected void register(FieldParserRegistry registry) {
		super.register(registry);
		registry.addConstraint(new UniqueConstraintParser());
	}

	@Override
	protected void register(ComponentValidatorRegistry registry) {
		super.register(registry);
	}
	
	protected void register(ComponentTransformerRegistry registry) {
		registry.add(new UniqueSchemaTransformer());
	}
	
	@Override
	protected void register(FieldContentValidatorFactoryRegistry registry) {
		super.register(registry);
	}

	protected void register(DataValidatorFactoryRegistry registry, CRUDRepository repository) {
		registry.addFieldFactory(new UniqueDataValidatorFactory(repository));
	}
	
}

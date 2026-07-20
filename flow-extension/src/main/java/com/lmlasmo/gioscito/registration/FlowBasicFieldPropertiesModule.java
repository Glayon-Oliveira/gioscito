package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentTransformerRegistration;
import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InteceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.registration.DataValidatorRegistration;
import com.lmlasmo.gioscito.core.flow.registration.HookRegistration;
import com.lmlasmo.gioscito.core.flow.registration.InteceptorRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.scheme.property.support.CascadeDeleteHook;
import com.lmlasmo.gioscito.scheme.property.support.CascadeDeleteInputInteceptorFactory;
import com.lmlasmo.gioscito.scheme.property.support.CascadePropertyParser;
import com.lmlasmo.gioscito.scheme.property.support.ReadonlyInputInteceptorFactory;
import com.lmlasmo.gioscito.scheme.property.support.ReadonlyPropertyParser;
import com.lmlasmo.gioscito.scheme.property.support.RequiredInputInteceptorFactory;
import com.lmlasmo.gioscito.scheme.property.support.RequiredPropertyParser;
import com.lmlasmo.gioscito.scheme.property.support.SnapshotInputInteceptorFactory;
import com.lmlasmo.gioscito.scheme.property.support.SnapshotPropertyParser;
import com.lmlasmo.gioscito.scheme.property.support.SnapshotSchemeValidator;
import com.lmlasmo.gioscito.scheme.property.support.UpdatedInputInteceptorFactory;
import com.lmlasmo.gioscito.scheme.property.support.UpdatedPropertyParser;

@AutoService({
	FieldParserRegistration.class,
	ComponentValidatorRegistration.class,
	ComponentTransformerRegistration.class,
	FieldContentValidatorRegistration.class,
	FieldContentTransformerRegistration.class,
	DataValidatorRegistration.class,
	InteceptorRegistration.class,
	HookRegistration.class
})
public class FlowBasicFieldPropertiesModule extends BasicFieldPropertiesModule implements DataValidatorRegistration,
	InteceptorRegistration, HookRegistration {
	
	public FlowBasicFieldPropertiesModule() {
		setDenyNull(Set.of(CRUDRepository.class));
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				 super.requires(),
				 DataValidatorRegistration.super.requires(),
				 InteceptorRegistration.super.requires(),
				 HookRegistration.super.requires()
				);
	}
	
	@Override
	public void register() {
		super.register();
		
		CRUDRepository repository = get(CRUDRepository.class);
		
		getAndExecute(DataValidatorFactoryRegistry.class, r -> register(r, repository));
		getAndExecute(InteceptorFactoryRegistry.class, r -> register(r, repository));
		getAndExecute(HookFactoryRegistry.class, r -> register(r, repository));
	}
	
	@Override
	protected void register(FieldParserRegistry registry) {
		super.register(registry);
		registry.addProperty(new RequiredPropertyParser())
		.addProperty(new ReadonlyPropertyParser())
		.addProperty(new UpdatedPropertyParser())
		.addProperty(new CascadePropertyParser())
		.addProperty(new SnapshotPropertyParser());
	}
	
	@Override
	protected void register(ComponentValidatorRegistry registry) {
		super.register(registry);
		registry.add(new SnapshotSchemeValidator());
	}
	
	@Override
	protected void register(ComponentTransformerRegistry registry) {
		super.register(registry);
	}
	
	@Override
	protected void register(FieldContentValidatorFactoryRegistry registry) {
		super.register(registry);
	}
	
	@Override
	protected void register(FieldContentTransformerFactoryRegistry registry) {
		super.register(registry);
	}
	
	protected void register(DataValidatorFactoryRegistry registry, CRUDRepository repository) {}
	
	protected void register(HookFactoryRegistry registry, CRUDRepository repository) {
		registry.addDelete(new CascadeDeleteHook(repository));
	}

	protected void register(InteceptorFactoryRegistry registry, CRUDRepository repository) {
		registry.addInput(new UpdatedInputInteceptorFactory())
		.addInput(new ReadonlyInputInteceptorFactory())
		.addInput(new RequiredInputInteceptorFactory())
		.addInput(new CascadeDeleteInputInteceptorFactory(repository))
		.addInput(new SnapshotInputInteceptorFactory(repository));
	}
	
}

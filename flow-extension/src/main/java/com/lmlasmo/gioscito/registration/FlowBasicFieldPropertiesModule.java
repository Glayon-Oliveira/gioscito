package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentTransformerRegistration;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.registration.DataValidatorRegistration;
import com.lmlasmo.gioscito.core.flow.registration.HookRegistration;
import com.lmlasmo.gioscito.core.flow.registration.InterceptorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.schema.property.support.CascadeDeleteHook;
import com.lmlasmo.gioscito.schema.property.support.CascadeDeleteInputInterceptorFactory;
import com.lmlasmo.gioscito.schema.property.support.CascadePropertyParser;
import com.lmlasmo.gioscito.schema.property.support.ReadonlyInputInterceptorFactory;
import com.lmlasmo.gioscito.schema.property.support.ReadonlyPropertyParser;
import com.lmlasmo.gioscito.schema.property.support.RequiredInputInterceptorFactory;
import com.lmlasmo.gioscito.schema.property.support.RequiredPropertyParser;
import com.lmlasmo.gioscito.schema.property.support.SnapshotInputInterceptorFactory;
import com.lmlasmo.gioscito.schema.property.support.SnapshotPropertyParser;
import com.lmlasmo.gioscito.schema.property.support.SnapshotSchemaValidator;
import com.lmlasmo.gioscito.schema.property.support.UpdatedInputInterceptorFactory;
import com.lmlasmo.gioscito.schema.property.support.UpdatedPropertyParser;

@AutoService({
	FieldParserRegistration.class,
	ComponentValidatorRegistration.class,
	ComponentTransformerRegistration.class,
	FieldContentValidatorRegistration.class,
	FieldContentTransformerRegistration.class,
	DataValidatorRegistration.class,
	InterceptorRegistration.class,
	HookRegistration.class
})
public class FlowBasicFieldPropertiesModule extends BasicFieldPropertiesModule implements DataValidatorRegistration,
	InterceptorRegistration, HookRegistration {
	
	public FlowBasicFieldPropertiesModule() {
		setDenyNull(Set.of(CRUDRepository.class));
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				 super.requires(),
				 DataValidatorRegistration.super.requires(),
				 InterceptorRegistration.super.requires(),
				 HookRegistration.super.requires()
				);
	}
	
	@Override
	public void register() {
		super.register();
		
		CRUDRepository repository = get(CRUDRepository.class);
		
		getAndExecute(DataValidatorFactoryRegistry.class, r -> register(r, repository));
		getAndExecute(InterceptorFactoryRegistry.class, r -> register(r, repository));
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
		registry.add(new SnapshotSchemaValidator());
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

	protected void register(InterceptorFactoryRegistry registry, CRUDRepository repository) {
		registry.addInput(new UpdatedInputInterceptorFactory())
		.addInput(new ReadonlyInputInterceptorFactory())
		.addInput(new RequiredInputInterceptorFactory())
		.addInput(new CascadeDeleteInputInterceptorFactory(repository))
		.addInput(new SnapshotInputInterceptorFactory(repository));
	}
	
}

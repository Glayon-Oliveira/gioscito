package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentParserRegistration;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.registration.DataValidatorRegistration;
import com.lmlasmo.gioscito.core.flow.registration.InterceptorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.schema.type.support.CollectionReferenceContentParserFactory;
import com.lmlasmo.gioscito.schema.type.support.CollectionReferenceDataValidatorFactory;
import com.lmlasmo.gioscito.schema.type.support.CollectionReferenceInputInterceptorFactory;
import com.lmlasmo.gioscito.schema.type.support.CollectionReferenceParser;
import com.lmlasmo.gioscito.schema.type.support.CollectionReferenceSchemaTransformer;
import com.lmlasmo.gioscito.schema.type.support.CollectionReferenceSchemaValidator;

@AutoService({
	FieldParserRegistration.class,
	ComponentValidatorRegistration.class,
	ComponentTransformerRegistration.class,
	FieldContentParserRegistration.class,
	DataValidatorRegistration.class,
	InterceptorRegistration.class
})
public class FlowBasicFieldTypesModule extends BasicFieldTypesModule implements DataValidatorRegistration,
	InterceptorRegistration {
	
	public FlowBasicFieldTypesModule() {
		setDenyNull(Set.of(CRUDRepository.class));
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				super.requires(),
				DataValidatorRegistration.super.requires(),
				InterceptorRegistration.super.requires()
				);
	}
	
	@Override
	public void register() {
		super.register();
		
		CRUDRepository repository = get(CRUDRepository.class);
		
		getAndExecute(DataValidatorFactoryRegistry.class, r -> register(r, repository));
		getAndExecute(InterceptorFactoryRegistry.class, r -> register(r, repository));
	}
	
	@Override
	protected void register(FieldParserRegistry registry) {
		super.register(registry);
		registry.addType(new CollectionReferenceParser());
	}

	@Override
	protected void register(ComponentValidatorRegistry registry) {
		super.register(registry);
		registry.add(new CollectionReferenceSchemaValidator());
	}

	@Override
	protected void register(ComponentTransformerRegistry registry) {
		super.register(registry);
		registry.add(new CollectionReferenceSchemaTransformer());
	}

	@Override
	protected void register(FieldContentParserFactoryRegistry registry) {
		super.register(registry);
		registry.add(new CollectionReferenceContentParserFactory());
	}

	protected void register(DataValidatorFactoryRegistry registry, CRUDRepository repository) {
		registry.addFieldFactory(new CollectionReferenceDataValidatorFactory(repository));
	}

	protected void register(InterceptorFactoryRegistry registry, CRUDRepository repository) {
		registry.addInput(new CollectionReferenceInputInterceptorFactory(repository));
	}

}

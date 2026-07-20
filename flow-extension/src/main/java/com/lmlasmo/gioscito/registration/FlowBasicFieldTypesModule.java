package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentParserRegistration;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InteceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.registration.DataValidatorRegistration;
import com.lmlasmo.gioscito.core.flow.registration.InteceptorRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.scheme.type.support.CollectionReferenceContentParserFactory;
import com.lmlasmo.gioscito.scheme.type.support.CollectionReferenceDataValidatorFactory;
import com.lmlasmo.gioscito.scheme.type.support.CollectionReferenceInputInteceptorFactory;
import com.lmlasmo.gioscito.scheme.type.support.CollectionReferenceParser;
import com.lmlasmo.gioscito.scheme.type.support.CollectionReferenceSchemeTransformer;
import com.lmlasmo.gioscito.scheme.type.support.CollectionReferenceSchemeValidator;

@AutoService({
	FieldParserRegistration.class,
	ComponentValidatorRegistration.class,
	ComponentTransformerRegistration.class,
	FieldContentParserRegistration.class,
	DataValidatorRegistration.class,
	InteceptorRegistration.class
})
public class FlowBasicFieldTypesModule extends BasicFieldTypesModule implements DataValidatorRegistration,
	InteceptorRegistration {
	
	public FlowBasicFieldTypesModule() {
		setDenyNull(Set.of(CRUDRepository.class));
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				super.requires(),
				DataValidatorRegistration.super.requires(),
				InteceptorRegistration.super.requires()
				);
	}
	
	@Override
	public void register() {
		super.register();
		
		CRUDRepository repository = get(CRUDRepository.class);
		
		getAndExecute(DataValidatorFactoryRegistry.class, r -> register(r, repository));
		getAndExecute(InteceptorFactoryRegistry.class, r -> register(r, repository));
	}
	
	@Override
	protected void register(FieldParserRegistry registry) {
		super.register(registry);
		registry.addType(new CollectionReferenceParser());
	}

	@Override
	protected void register(ComponentValidatorRegistry registry) {
		super.register(registry);
		registry.add(new CollectionReferenceSchemeValidator());
	}

	@Override
	protected void register(ComponentTransformerRegistry registry) {
		super.register(registry);
		registry.add(new CollectionReferenceSchemeTransformer());
	}

	@Override
	protected void register(FieldContentParserFactoryRegistry registry) {
		super.register(registry);
		registry.add(new CollectionReferenceContentParserFactory());
	}

	protected void register(DataValidatorFactoryRegistry registry, CRUDRepository repository) {
		registry.addFieldFactory(new CollectionReferenceDataValidatorFactory(repository));
	}

	protected void register(InteceptorFactoryRegistry registry, CRUDRepository repository) {
		registry.addInput(new CollectionReferenceInputInteceptorFactory(repository));
	}

}

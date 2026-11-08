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
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.schema.type.BooleanTypeSupport;
import com.lmlasmo.gioscito.schema.type.DateTimeTypeSupport;
import com.lmlasmo.gioscito.schema.type.DateTypeSupport;
import com.lmlasmo.gioscito.schema.type.DecimalTypeSupport;
import com.lmlasmo.gioscito.schema.type.EmailTypeSupport;
import com.lmlasmo.gioscito.schema.type.EnumTypeSupport;
import com.lmlasmo.gioscito.schema.type.IntegerTypeSupport;
import com.lmlasmo.gioscito.schema.type.StringTypeSupport;
import com.lmlasmo.gioscito.schema.type.TimeTypeSupport;
import com.lmlasmo.gioscito.schema.type.TimeZoneTypeSupport;
import com.lmlasmo.gioscito.schema.type.URLTypeSupport;
import com.lmlasmo.gioscito.schema.type.UUIDTypeSupport;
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
public class FieldTypesCommonModule extends AbstractRegistration implements FieldParserRegistration, ComponentTransformerRegistration,
		ComponentValidatorRegistration, FieldContentParserRegistration, DataValidatorRegistration,
		InterceptorRegistration {
	
	public FieldTypesCommonModule() {
		setDenyNull(Set.of(CRUDRepository.class));
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
		        FieldParserRegistration.super.requires(),
		        ComponentTransformerRegistration.super.requires(),
		        ComponentValidatorRegistration.super.requires(),
		        FieldContentParserRegistration.super.requires(),
		        DataValidatorRegistration.super.requires(),
				InterceptorRegistration.super.requires()
		    );
	}
	
	@Override
	public void register() {
		CRUDRepository repository = get(CRUDRepository.class);
		
		getAndExecute(FieldParserRegistry.class, this::register);
		getAndExecute(ComponentValidatorRegistry.class, this::register);
		getAndExecute(ComponentTransformerRegistry.class, this::register);
		getAndExecute(FieldContentParserFactoryRegistry.class, this::register);
		getAndExecute(DataValidatorFactoryRegistry.class, r -> register(r, repository));
		getAndExecute(InterceptorFactoryRegistry.class, r -> register(r, repository));
	}
	
	protected void register(FieldParserRegistry registry) {
		if(registry == null) return;
		
		registry.addType(StringTypeSupport.typeParser())
		.addType(IntegerTypeSupport.typeParser())
		.addType(DecimalTypeSupport.typeParser())
		.addType(BooleanTypeSupport.typeParser())
		.addType(EnumTypeSupport.typeParser())
		.addType(EnumTypeSupport.typeParser())
		.addType(DateTypeSupport.typeParser())
		.addType(TimeTypeSupport.typeParser())
		.addType(DateTimeTypeSupport.typeParser())
		.addType(TimeZoneTypeSupport.typeParser())
		.addType(EmailTypeSupport.typeParser())
		.addType(URLTypeSupport.typeParser())
		.addType(UUIDTypeSupport.typeParser())
		.addType(new CollectionReferenceParser());
	}

	protected void register(ComponentValidatorRegistry registry) {
		if(registry == null) return;
		
		registry.add(new CollectionReferenceSchemaValidator());
	}

	protected void register(ComponentTransformerRegistry registry) {
		if(registry == null) return;
		
		registry.add(new CollectionReferenceSchemaTransformer());
	}

	protected void register(FieldContentParserFactoryRegistry registry) {
		if(registry == null) return;
		
		registry.add(StringTypeSupport.contentParserFactory())
		.add(IntegerTypeSupport.contentParserFactory())
		.add(DecimalTypeSupport.contentParserFactory())
		.add(BooleanTypeSupport.contentParserFactory())
		.add(EnumTypeSupport.contentParserFactory())
		.add(DateTypeSupport.contentParserFactory())
		.add(TimeTypeSupport.contentParserFactory())
		.add(DateTimeTypeSupport.contentParserFactory())
		.add(TimeZoneTypeSupport.contentParserFactory())
		.add(EmailTypeSupport.contentParserFactory())
		.add(URLTypeSupport.contentParserFactory())
		.add(UUIDTypeSupport.contentParserFactory())
		.add(new CollectionReferenceContentParserFactory());
	}
	
	protected void register(DataValidatorFactoryRegistry registry, CRUDRepository repository) {
		registry.addFieldFactory(new CollectionReferenceDataValidatorFactory(repository));
	}

	protected void register(InterceptorFactoryRegistry registry, CRUDRepository repository) {
		registry.addInput(new CollectionReferenceInputInterceptorFactory(repository));
	}

}

package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentParserRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.scheme.type.ArrayTypeSupport;
import com.lmlasmo.gioscito.scheme.type.BooleanTypeSupport;
import com.lmlasmo.gioscito.scheme.type.DateTimeTypeSupport;
import com.lmlasmo.gioscito.scheme.type.DateTypeSupport;
import com.lmlasmo.gioscito.scheme.type.DecimalTypeSupport;
import com.lmlasmo.gioscito.scheme.type.EmailTypeSupport;
import com.lmlasmo.gioscito.scheme.type.EnumTypeSupport;
import com.lmlasmo.gioscito.scheme.type.IntegerTypeSupport;
import com.lmlasmo.gioscito.scheme.type.StringTypeSupport;
import com.lmlasmo.gioscito.scheme.type.StructReferenceTypeSupport;
import com.lmlasmo.gioscito.scheme.type.TimeTypeSupport;
import com.lmlasmo.gioscito.scheme.type.TimeZoneTypeSupport;
import com.lmlasmo.gioscito.scheme.type.URLTypeSupport;
import com.lmlasmo.gioscito.scheme.type.UUIDTypeSupport;
import com.lmlasmo.gioscito.scheme.type.support.StructReferenceSchemeTransformer;
import com.lmlasmo.gioscito.scheme.type.support.StructReferenceSchemeValidator;

@AutoService({
	FieldParserRegistration.class,
	ComponentValidatorRegistration.class,
	ComponentTransformerRegistration.class,
	FieldContentParserRegistration.class
})
public class BasicFieldTypesModule extends AbstractRegistration implements FieldParserRegistration, ComponentTransformerRegistration,
		ComponentValidatorRegistration, FieldContentParserRegistration {
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
		        FieldParserRegistration.super.requires(),
		        ComponentTransformerRegistration.super.requires(),
		        ComponentValidatorRegistration.super.requires(),
		        FieldContentParserRegistration.super.requires()
		    );
	}
	
	@Override
	public void register() {
		getAndExecute(FieldParserRegistry.class, this::register);
		getAndExecute(ComponentValidatorRegistry.class, this::register);
		getAndExecute(ComponentTransformerRegistry.class, this::register);
		getAndExecute(FieldContentParserFactoryRegistry.class, this::register);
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
		.addType(StructReferenceTypeSupport.typeParser())
		.addType(ArrayTypeSupport.typeParser(registry));
	}

	protected void register(ComponentValidatorRegistry registry) {
		if(registry == null) return;
		
		registry.add(StructReferenceTypeSupport.schemeValidator())
		.addAfter(ArrayTypeSupport.schemeValidator(registry), StructReferenceSchemeValidator.class);
	}

	protected void register(ComponentTransformerRegistry registry) {
		if(registry == null) return;
		
		registry.add(StructReferenceTypeSupport.schemeTransformer(registry))
		.addAfter(ArrayTypeSupport.schemeTransformer(registry), StructReferenceSchemeTransformer.class);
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
		.add(UUIDTypeSupport.contentParserFactory());
	}

}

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
		
		registry.addType(new StringTypeSupport.TypeParser())
		.addType(new IntegerTypeSupport.TypeParser())
		.addType(new DecimalTypeSupport.TypeParser())
		.addType(new BooleanTypeSupport.TypeParser())
		.addType(new EnumTypeSupport.TypeParser())
		.addType(new EnumTypeSupport.TypeParser())
		.addType(new DateTypeSupport.TypeParser())
		.addType(new TimeTypeSupport.TypeParser())
		.addType(new DateTimeTypeSupport.TypeParser())
		.addType(new TimeZoneTypeSupport.TypeParser())
		.addType(new EmailTypeSupport.TypeParser())
		.addType(new URLTypeSupport.TypeParser())
		.addType(new UUIDTypeSupport.TypeParser())
		.addType(new StructReferenceTypeSupport.TypeParser())
		.addType(new ArrayTypeSupport.TypeParser(registry));
	}

	protected void register(ComponentValidatorRegistry registry) {
		if(registry == null) return;
		
		registry.add(new StructReferenceTypeSupport.SchemeValidator())
		.addAfter(new ArrayTypeSupport.SchemeValidator(registry), StructReferenceTypeSupport.SchemeValidator.class);
	}

	protected void register(ComponentTransformerRegistry registry) {
		if(registry == null) return;
		
		registry.add(new StructReferenceTypeSupport.SchemeTransformer(registry))
		.addAfter(new ArrayTypeSupport.SchemeTransformer(registry), StructReferenceTypeSupport.SchemeTransformer.class);
	}

	protected void register(FieldContentParserFactoryRegistry registry) {
		if(registry == null) return;
		
		registry.add(new StringTypeSupport.ParserFactory())
		.add(new IntegerTypeSupport.ParserFactory())
		.add(new DecimalTypeSupport.ParserFactory())
		.add(new BooleanTypeSupport.ParserFactory())
		.add(new EnumTypeSupport.ParserFactory())
		.add(new DateTypeSupport.ParserFactory())
		.add(new TimeTypeSupport.ParserFactory())
		.add(new DateTimeTypeSupport.ParserFactory())
		.add(new TimeZoneTypeSupport.ContentParser())
		.add(new EmailTypeSupport.ParserFactory())
		.add(new URLTypeSupport.ParserFactory())
		.add(new UUIDTypeSupport.ParserFactory());
	}

}

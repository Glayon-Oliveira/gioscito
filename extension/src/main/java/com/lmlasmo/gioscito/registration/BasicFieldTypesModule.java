package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentParserRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.schema.type.ArrayTypeSupport;
import com.lmlasmo.gioscito.schema.type.BooleanTypeSupport;
import com.lmlasmo.gioscito.schema.type.DateTimeTypeSupport;
import com.lmlasmo.gioscito.schema.type.DateTypeSupport;
import com.lmlasmo.gioscito.schema.type.DecimalTypeSupport;
import com.lmlasmo.gioscito.schema.type.EmailTypeSupport;
import com.lmlasmo.gioscito.schema.type.EnumTypeSupport;
import com.lmlasmo.gioscito.schema.type.IntegerTypeSupport;
import com.lmlasmo.gioscito.schema.type.StringTypeSupport;
import com.lmlasmo.gioscito.schema.type.StructReferenceTypeSupport;
import com.lmlasmo.gioscito.schema.type.TimeTypeSupport;
import com.lmlasmo.gioscito.schema.type.TimeZoneTypeSupport;
import com.lmlasmo.gioscito.schema.type.URLTypeSupport;
import com.lmlasmo.gioscito.schema.type.UUIDTypeSupport;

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
		
		registry.add(new StructReferenceTypeSupport.SchemaValidator())
		.addAfter(new ArrayTypeSupport.SchemaValidator(registry), StructReferenceTypeSupport.SchemaValidator.class);
	}

	protected void register(ComponentTransformerRegistry registry) {
		if(registry == null) return;
		
		registry.add(new StructReferenceTypeSupport.SchemaTransformer(registry))
		.addAfter(new ArrayTypeSupport.SchemaTransformer(registry), StructReferenceTypeSupport.SchemaTransformer.class);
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

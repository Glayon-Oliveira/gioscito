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
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.schema.constraint.FutureConstraintSupport;
import com.lmlasmo.gioscito.schema.constraint.LengthConstraintSupport;
import com.lmlasmo.gioscito.schema.constraint.MaxConstraintSupport;
import com.lmlasmo.gioscito.schema.constraint.MinConstraintSupport;
import com.lmlasmo.gioscito.schema.constraint.NotBlankConstraintSupport;
import com.lmlasmo.gioscito.schema.constraint.NotNullConstraintSupport;
import com.lmlasmo.gioscito.schema.constraint.PastConstraintSupport;
import com.lmlasmo.gioscito.schema.constraint.RegexConstraintSupport;
import com.lmlasmo.gioscito.schema.constraint.SizeConstraintSupport;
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
public class FieldConstraintsCommonModule extends AbstractRegistration implements FieldParserRegistration,
	ComponentValidatorRegistration, ComponentTransformerRegistration, FieldContentValidatorRegistration,
	DataValidatorRegistration {
	
	public FieldConstraintsCommonModule() {
		setDenyNull(Set.of(CRUDRepository.class));
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				FieldParserRegistration.super.requires(),
				ComponentValidatorRegistration.super.requires(),
				FieldContentValidatorRegistration.super.requires(),
				ComponentTransformerRegistration.super.requires(),
				DataValidatorRegistration.super.requires()
				);
	}
	
	@Override
	public void register() {
		CRUDRepository repository = get(CRUDRepository.class);
		
		getAndExecute(FieldParserRegistry.class, this::register);
		getAndExecute(ComponentValidatorRegistry.class, this::register);
		getAndExecute(ComponentTransformerRegistry.class, r -> register(r));
		getAndExecute(FieldContentValidatorFactoryRegistry.class, this::register);
		getAndExecute(DataValidatorFactoryRegistry.class, r -> register(r, repository));
	}

	protected void register(FieldParserRegistry registry) {
		registry.addConstraint(MinConstraintSupport.constraintParser())
		.addConstraint(MaxConstraintSupport.constraintParser())
		.addConstraint(NotNullConstraintSupport.constraintParser())
		.addConstraint(NotBlankConstraintSupport.constraintParser())
		.addConstraint(SizeConstraintSupport.constraintParser())
		.addConstraint(FutureConstraintSupport.constraintParser())
		.addConstraint(PastConstraintSupport.constraintParser())
		.addConstraint(RegexConstraintSupport.constraintParser())
		.addConstraint(LengthConstraintSupport.constraintParser())
		.addConstraint(new UniqueConstraintParser());
	}
	
	protected void register(ComponentValidatorRegistry registry) {
		registry.add(MinConstraintSupport.schemaValidator());
	}
	
	protected void register(ComponentTransformerRegistry registry) {
		registry.add(new UniqueSchemaTransformer());
	}

	protected void register(FieldContentValidatorFactoryRegistry registry) {
		registry.addConstraint(MinConstraintSupport.contentValidatorFactory())
		.addConstraint(MaxConstraintSupport.contentValidatorFactory())
		.addConstraint(NotNullConstraintSupport.contentValidatorFactory())
		.addConstraint(NotBlankConstraintSupport.contentValidatorFactory())
		.addConstraint(SizeConstraintSupport.contentValidatorFactory())
		.addConstraint(FutureConstraintSupport.contentValidatorFactory())
		.addConstraint(PastConstraintSupport.contentValidatorFactory())
		.addConstraint(RegexConstraintSupport.contentValidatorFactory())
		.addConstraint(LengthConstraintSupport.contentValidatorFactory());
	}
	
	protected void register(DataValidatorFactoryRegistry registry, CRUDRepository repository) {
		registry.addFieldFactory(new UniqueDataValidatorFactory(repository));
	}

}

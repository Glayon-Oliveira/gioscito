package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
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

@AutoService({
	FieldParserRegistration.class,
	ComponentValidatorRegistration.class,
	FieldContentValidatorRegistration.class
})
public class BasicFieldConstraintsModule extends AbstractRegistration implements FieldParserRegistration,
	ComponentValidatorRegistration, FieldContentValidatorRegistration {
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				FieldParserRegistration.super.requires(),
				ComponentValidatorRegistration.super.requires(),
				FieldContentValidatorRegistration.super.requires()
				);
	}
	
	@Override
	public void register() {
		getAndExecute(FieldParserRegistry.class, this::register);
		getAndExecute(ComponentValidatorRegistry.class, this::register);
		getAndExecute(FieldContentValidatorFactoryRegistry.class, this::register);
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
		.addConstraint(LengthConstraintSupport.constraintParser());
	}
	
	protected void register(ComponentValidatorRegistry registry) {
		registry.add(MinConstraintSupport.schemaValidator());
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

}

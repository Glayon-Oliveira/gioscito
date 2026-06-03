package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.scheme.constraint.FutureConstraintSupport;
import com.lmlasmo.gioscito.scheme.constraint.LengthConstraintSupport;
import com.lmlasmo.gioscito.scheme.constraint.MaxConstraintSupport;
import com.lmlasmo.gioscito.scheme.constraint.MinConstraintSupport;
import com.lmlasmo.gioscito.scheme.constraint.NotBlankConstraintSupport;
import com.lmlasmo.gioscito.scheme.constraint.NotNullConstraintSupport;
import com.lmlasmo.gioscito.scheme.constraint.PastConstraintSupport;
import com.lmlasmo.gioscito.scheme.constraint.RegexConstraintSupport;
import com.lmlasmo.gioscito.scheme.constraint.SizeConstraintSupport;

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
		registry.addConstraint(new MinConstraintSupport.ConstraintParser())
		.addConstraint(new MaxConstraintSupport.ConstraintParser())
		.addConstraint(new NotNullConstraintSupport.ConstraintParser())
		.addConstraint(new NotBlankConstraintSupport.ConstraintParser())
		.addConstraint(new SizeConstraintSupport.ConstraintParser())
		.addConstraint(new FutureConstraintSupport.ConstraintParser())
		.addConstraint(new PastConstraintSupport.ConstraintParser())
		.addConstraint(new RegexConstraintSupport.ConstraintParser())
		.addConstraint(new LengthConstraintSupport.ConstraintParser());
	}
	
	protected void register(ComponentValidatorRegistry registry) {
		registry.add(new MinConstraintSupport.SchemeValidator());
	}

	protected void register(FieldContentValidatorFactoryRegistry registry) {
		registry.addConstraint(new MinConstraintSupport.ValidatorFactory())
		.addConstraint(new MaxConstraintSupport.ValidatorFactory())
		.addConstraint(new NotNullConstraintSupport.ValidatorFactory())
		.addConstraint(new NotBlankConstraintSupport.ValidatorFactory())
		.addConstraint(new SizeConstraintSupport.ValidatorFactory())
		.addConstraint(new FutureConstraintSupport.ValidatorFactory())
		.addConstraint(new PastConstraintSupport.ValidatorFactory())
		.addConstraint(new RegexConstraintSupport.ValidatorFactory())
		.addConstraint(new LengthConstraintSupport.ValidatorFactory());
	}

}

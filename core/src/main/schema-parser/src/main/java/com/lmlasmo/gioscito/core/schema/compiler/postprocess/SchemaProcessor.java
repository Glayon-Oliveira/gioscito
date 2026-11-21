package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.SchemaProvider;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.util.PreValidator;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SchemaProcessor {
	
	@NonNull private ComponentValidatorRegistry validatorRegistry;
	@NonNull private ComponentTransformerRegistry transformerRegistry;
	@NonNull private SchemaProvider schemaProvider;
	@NonNull private DefaultPropertyValidator defaultPropertyValidator;
	
	public SchemaProcessor(GioscitoContext context) {
		this(
			context.getComponentValidatorRegistry(),
			context.getComponentTransformerRegistry(),
			context.getSchemaProvider(),
			new DefaultPropertyValidator(context)
		);
	}
	
	public FullSchema process(@NonNull FullSchema schema) {
		setFullSchema(schema, false);
		
		FullSchema transformed = transformStructReferences(schema);
		setFullSchema(transformed, false);
		
		transformed = transform(transformed, true, transformerRegistry.getTransformers());
		setFullSchema(transformed, false);
		
		validate(transformed);
		
		transformed = transform(transformed, false, transformerRegistry.getTransformers());
		setFullSchema(transformed, true);
		
		validatePipe(transformed);
		
		return transformed;
	}

	private FullSchema transformStructReferences(FullSchema schema) {
		StructReferenceTransformer transformer = new StructReferenceTransformer();
		
		return transformer.transform(schema);
	}
	
	private FullSchema transform(FullSchema schema, boolean preValidator, Set<ComponentTransformer> transformers) {
		FullSchema transformed = schema;
		
		for(ComponentTransformer transformer: transformers) {
			boolean isPresent = transformer.getClass().isAnnotationPresent(PreValidator.class);
			
			if(preValidator == isPresent) {
				transformed = transformer.transform(transformed);
			}
		}
		
		return transformed;	
	}
	
	private void validate(FullSchema fullSchema) {
		ComponentValidationResult result = this.defaultPropertyValidator.validate(fullSchema);
		
		result = validatorRegistry.getValidators().stream()
				.filter(v -> !(v instanceof PipeSchemaValidator))
				.map(v -> v.validate(fullSchema))
				.reduce(result, ComponentValidationResult::merge);
		
		if(result.isFailure()) {
			throw new FullSchemaValidationException(result.getErrors());
		}
	}
	
	private void validatePipe(FullSchema schema) {
		PipeSchemaBaseValidator validator = new PipeSchemaBaseValidator();
		
		ComponentValidationResult result = validator.validate(schema);
		
		if(result.isFailure()) {
			throw new FullSchemaValidationException(result.getErrors());
		}
		
		result = validatorRegistry.getValidators().stream()
				.filter(v -> v instanceof PipeSchemaValidator)
				.map(v -> v.validate(schema))
				.reduce(result, ComponentValidationResult::merge);
		
		if(result.isFailure()) {
			throw new FullSchemaValidationException(result.getErrors());
		}
	}
	
	private void setFullSchema(FullSchema schema, boolean finished) {
		((SchemaProviderImpl) this.schemaProvider).setFullSchema(schema, finished);
	}
	
}

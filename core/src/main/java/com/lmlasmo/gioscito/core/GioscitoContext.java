package com.lmlasmo.gioscito.core;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.flow.FlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.PipeStepExecutorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.WithContentBuilderContext;
import com.lmlasmo.gioscito.core.flow.WithFlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.CollectionReservedFieldNames;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaParserContext;
import com.lmlasmo.gioscito.core.schema.compiler.StepTemplateRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.WithSchemaParserContext;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.SchemaProviderImpl;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter(value = AccessLevel.PRIVATE)
public class GioscitoContext implements BaseContext, SchemaParserContext, FlowBuilderContext {

	@NonNull private FieldParserRegistry fieldParserRegistry = FieldParserRegistry.open();
	@NonNull private ResourceComponentParserRegistry resourceParserRegistry = ResourceComponentParserRegistry.open();
	@NonNull private ComponentValidatorRegistry componentValidatorRegistry = ComponentValidatorRegistry.open();
	@NonNull private ComponentTransformerRegistry componentTransformerRegistry = ComponentTransformerRegistry.open();
	@NonNull private StepTemplateRegistry stepTemplateRegistry = StepTemplateRegistry.open();
	
	@NonNull private DefaultPropertyOptionParserRegistry defaultPropertyOptionParserRegistry = DefaultPropertyOptionParserRegistry.open();
	@NonNull private DefaultPropertyOptionValidatorRegistry defaultPropertyOptionValidatorRegistry = DefaultPropertyOptionValidatorRegistry.open();
	
	@NonNull private FieldContentParserFactoryRegistry fieldContentParserFactoryRegistry = FieldContentParserFactoryRegistry.open();
	@NonNull private FieldContentValidatorFactoryRegistry fieldContentValidatorFactoryRegistry = FieldContentValidatorFactoryRegistry.open();
	@NonNull private FieldContentTransformerFactoryRegistry fieldContentTransformerFactoryRegistry = FieldContentTransformerFactoryRegistry.open();
	@NonNull private AttributeContentFactoryRegistry attributeContentFactoryRegistry = AttributeContentFactoryRegistry.open();
	
	@NonNull private FilterFactoryRegistry filterFactoryRegistry = FilterFactoryRegistry.open();
	@NonNull private InterceptorFactoryRegistry interceptorFactoryRegistry = InterceptorFactoryRegistry.open();
	@NonNull private DataValidatorFactoryRegistry dataValidatorFactoryRegistry = DataValidatorFactoryRegistry.open();
	@NonNull private HookFactoryRegistry hookFactoryRegistry = HookFactoryRegistry.open();
	
	@NonNull private PipeStepExecutorFactoryRegistry pipeStepExecutorFactoryRegistry = PipeStepExecutorFactoryRegistry.open();
	
	@NonNull private CollectionReservedFieldNames collectionReservedFieldNames = new CollectionReservedFieldNames();
	
	@NonNull private Set<? extends AbstractRegistration> registrations = new LinkedHashSet<>();
	@NonNull private Set<Object> requiredEntities = new LinkedHashSet<>();
	
	@NonNull private SchemaProvider schemaProvider = new SchemaProviderImpl();
	
	@NonNull private CRUDRepository repository;
	
	private boolean closed = false;
	
	public GioscitoContext(CRUDRepository repository) {
		this.repository = repository;
	}
	
	public Set<Class<?>> requires() {
		return registrations.stream()
				.flatMap(r -> r.requires().stream())
				.collect(Collectors.toSet());
	}
	
	public static GioscitoContext.Configurer configurer(CRUDRepository repository) {
		return GioscitoContext.Configurer.newInstance(repository);
	}
	
	private GioscitoContext close() {
		this.closed = true;
		
	    this.registrations = Collections.unmodifiableSet(registrations);
	    
	    Set<Object> requiredEntities = new LinkedHashSet<>(this.requiredEntities);
	    requiredEntities.addAll(List.of(
    		this.fieldParserRegistry,
            this.resourceParserRegistry,
            this.stepTemplateRegistry,
            this.componentValidatorRegistry,
            this.componentTransformerRegistry,
            this.defaultPropertyOptionParserRegistry,
	        this.defaultPropertyOptionValidatorRegistry,
            this.fieldContentParserFactoryRegistry,
            this.fieldContentValidatorFactoryRegistry,
            this.fieldContentTransformerFactoryRegistry,
            this.attributeContentFactoryRegistry,
            this.filterFactoryRegistry,
            this.hookFactoryRegistry,
            this.interceptorFactoryRegistry,
            this.dataValidatorFactoryRegistry,
            this.pipeStepExecutorFactoryRegistry,
            this.repository
	    ));
	    
	    this.registrations
	    .stream()
	    .flatMap(r -> r.entities().stream())
	    .filter(e -> !requiredEntities.contains(e))
	    .forEach(requiredEntities::add);
	    
	    this.requiredEntities = Collections.unmodifiableSet(requiredEntities);
	    
	    this.register();
	    this.configureContexts();
	    
	    CloseableRegistry.closeAllIfOpen(
			this.fieldParserRegistry,
		    this.resourceParserRegistry,
		    this.componentValidatorRegistry,
		    this.componentTransformerRegistry,
		    this.stepTemplateRegistry,
		    this.defaultPropertyOptionParserRegistry,
	        this.defaultPropertyOptionValidatorRegistry,
		    this.fieldContentParserFactoryRegistry,
		    this.fieldContentValidatorFactoryRegistry,
		    this.fieldContentTransformerFactoryRegistry,
		    this.attributeContentFactoryRegistry,
		    this.filterFactoryRegistry,
		    this.hookFactoryRegistry,
		    this.interceptorFactoryRegistry,
		    this.dataValidatorFactoryRegistry,
		    this.pipeStepExecutorFactoryRegistry
    	);
	    
	    return this;
	}
	
	private void register() {
		Set<Class<?>> missingEntities = new HashSet<>();

	    for(Class<?> required : this.requires()) {
	        boolean has = requiredEntities.stream()
	            .anyMatch(required::isInstance);

	        if(!has) {
	            missingEntities.add(required);
	        }
	    }
	    
	    for(Class<?> missing: new LinkedHashSet<>(missingEntities)) {
	    	boolean contained = this.registrations
	    			.stream()
	    			.anyMatch(r -> r.contains(missing));
	    	
	    	if(contained) {
	    		missingEntities.remove(missing);
	    	}
	    }

	    if(!missingEntities.isEmpty()) {
	        throw new MissingEntitiesException(missingEntities);
	    }

	    this.registrations.forEach(r -> {
	        this.requiredEntities.stream()
	            .filter(e -> r.accept(e.getClass()))
	            .forEach(r::add);

	        r.register();
	    });
	}
	
	private void configureContexts() {
		this.setContext();
		this.setSchemaContext();
		this.setContentContext();
		this.setFlowContext();
	}
	
	private void setContext() {
		Stream.of(
			this.fieldParserRegistry.getTypes(),
	        this.fieldParserRegistry.getProperties(),
	        this.fieldParserRegistry.getConstraints(),
	        this.resourceParserRegistry.getResources(),
	        this.stepTemplateRegistry.getTemplates(),
	        this.componentValidatorRegistry.getValidators(),
	        this.componentTransformerRegistry.getTransformers(),
	        this.defaultPropertyOptionParserRegistry.getOptions(),
	        this.defaultPropertyOptionValidatorRegistry.getValidators(),
	        this.fieldContentParserFactoryRegistry.getFactories(),
	        this.fieldContentValidatorFactoryRegistry.getConstraints(),
	        this.fieldContentValidatorFactoryRegistry.getProperties(),
	        this.fieldContentTransformerFactoryRegistry.getProperties(),
	        this.attributeContentFactoryRegistry.getValidatorFactories(),
	        this.attributeContentFactoryRegistry.getTransformerFactories(),
	        this.filterFactoryRegistry.getFilterFactories(),
	        this.filterFactoryRegistry.getFilterChainFactories(),
	        this.interceptorFactoryRegistry.getInputFactories(),
	        this.interceptorFactoryRegistry.getOutputFactories(),
	        this.dataValidatorFactoryRegistry.getFieldFactories(),
	        this.hookFactoryRegistry.getOnCreate(),
	        this.hookFactoryRegistry.getOnUpdate(),
	        this.hookFactoryRegistry.getOnFind(),
	        this.hookFactoryRegistry.getOnDelete(),
	        this.pipeStepExecutorFactoryRegistry.getFactories()
		)
		.flatMap(Set::stream)
		.filter(e -> WithBaseContext.class.isInstance(e) || WithContext.class.isInstance(e))
		.forEach(w -> {
			if(w instanceof WithBaseContext with) {
				with.setContext(this);
			}else if(w instanceof WithContext with) {
				with.setContext(this);
			}
		});
	}
	
	private void setSchemaContext() {
		Stream.of(
			(Set<?>) this.fieldParserRegistry.getTypes(),
			(Set<?>) this.fieldParserRegistry.getProperties(),
			(Set<?>) this.fieldParserRegistry.getConstraints(),
			(Set<?>) this.resourceParserRegistry.getResources(),
			(Set<?>) this.stepTemplateRegistry.getTemplates(),
			(Set<?>) this.defaultPropertyOptionParserRegistry.getOptions(),
	        (Set<?>) this.defaultPropertyOptionValidatorRegistry.getValidators()
		)
		.flatMap(Set::stream)
		.filter(WithSchemaParserContext.class::isInstance)
		.map(WithSchemaParserContext.class::cast)
		.forEach(w -> w.setContext(this));
	}
	
	private void setContentContext() {
		Stream.of(
			this.stepTemplateRegistry.getTemplates(),
			this.componentValidatorRegistry.getValidators(),
	        this.componentTransformerRegistry.getTransformers(),
	        this.defaultPropertyOptionParserRegistry.getOptions(),
	        this.defaultPropertyOptionValidatorRegistry.getValidators(),
	        this.fieldContentParserFactoryRegistry.getFactories(),
	        this.fieldContentValidatorFactoryRegistry.getConstraints(),
	        this.fieldContentValidatorFactoryRegistry.getProperties(),
	        this.fieldContentTransformerFactoryRegistry.getProperties(),
	        this.attributeContentFactoryRegistry.getValidatorFactories(),
	        this.attributeContentFactoryRegistry.getTransformerFactories(),
	        this.pipeStepExecutorFactoryRegistry.getFactories()
		)
		.flatMap(Set::stream)
		.filter(WithContentBuilderContext.class::isInstance)
		.map(WithContentBuilderContext.class::cast)
		.forEach(w -> w.setContext(this));
	}
	
	private void setFlowContext() {
		Stream.of(
			this.stepTemplateRegistry.getTemplates(),
			this.defaultPropertyOptionParserRegistry.getOptions(),
		    this.defaultPropertyOptionValidatorRegistry.getValidators(),
			this.filterFactoryRegistry.getFilterFactories(),
	        this.filterFactoryRegistry.getFilterChainFactories(),
	        this.interceptorFactoryRegistry.getInputFactories(),
	        this.interceptorFactoryRegistry.getOutputFactories(),
	        this.dataValidatorFactoryRegistry.getFieldFactories(),
	        this.hookFactoryRegistry.getOnCreate(),
	        this.hookFactoryRegistry.getOnUpdate(),
	        this.hookFactoryRegistry.getOnFind(),
	        this.hookFactoryRegistry.getOnDelete(),
	        this.pipeStepExecutorFactoryRegistry.getFactories()
		)
		.flatMap(Set::stream)
		.filter(WithFlowBuilderContext.class::isInstance)
		.map(WithFlowBuilderContext.class::cast)
		.forEach(w -> w.setContext(this));
	}
	
	
	
	@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
	public static class Configurer {
		
		@NonNull private GioscitoContext context;
		
		public static Configurer newInstance(CRUDRepository repository) {
			return new Configurer(new GioscitoContext(repository));
		}
		
		public Configurer withRegistry(@NonNull FieldParserRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setFieldParserRegistry(registry);
		    return this;
		}

		public Configurer withRegistry(@NonNull ResourceComponentParserRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setResourceParserRegistry(registry);
		    return this;
		}
		
		public Configurer withRegistry(@NonNull StepTemplateRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setStepTemplateRegistry(registry);
		    return this;
		}

		public Configurer withRegistry(@NonNull ComponentValidatorRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setComponentValidatorRegistry(registry);
		    return this;
		}

		public Configurer withRegistry(@NonNull ComponentTransformerRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setComponentTransformerRegistry(registry);
		    return this;
		}
		
		public Configurer withRegistry(@NonNull DefaultPropertyOptionParserRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setDefaultPropertyOptionParserRegistry(registry);
		    return this;
		}
		
		public Configurer withRegistry(@NonNull DefaultPropertyOptionValidatorRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setDefaultPropertyOptionValidatorRegistry(registry);
		    return this;
		}

		public Configurer withRegistry(@NonNull FieldContentParserFactoryRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setFieldContentParserFactoryRegistry(registry);
		    return this;
		}

		public Configurer withRegistry(@NonNull FieldContentValidatorFactoryRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setFieldContentValidatorFactoryRegistry(registry);
		    return this;
		}

		public Configurer withRegistry(@NonNull FieldContentTransformerFactoryRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setFieldContentTransformerFactoryRegistry(registry);
		    return this;
		}

		public Configurer withRegistry(@NonNull AttributeContentFactoryRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setAttributeContentFactoryRegistry(registry);
		    return this;
		}

		public Configurer withRegistry(@NonNull FilterFactoryRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setFilterFactoryRegistry(registry);
		    return this;
		}

		public Configurer withRegistry(@NonNull InterceptorFactoryRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setInterceptorFactoryRegistry(registry);
		    return this;
		}

		public Configurer withRegistry(@NonNull DataValidatorFactoryRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setDataValidatorFactoryRegistry(registry);
		    return this;
		}
		
		public Configurer withRegistry(@NonNull HookFactoryRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setHookFactoryRegistry(registry);
		    return this;
		}
		
		public Configurer withRegistry(@NonNull PipeStepExecutorFactoryRegistry registry) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setPipeStepExecutorFactoryRegistry(registry);
		    return this;
		}
		
		public Configurer withRegistrations(@NonNull Set<?extends AbstractRegistration> registrations) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setRegistrations(new LinkedHashSet<>(registrations));
		    return this;
		}

		public Configurer withRequiredEntities(@NonNull Set<Object> requiredEntities) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setRequiredEntities(new LinkedHashSet<>(requiredEntities));
		    return this;
		}

		public Configurer addRequiredEntity(@NonNull Object entity) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.getRequiredEntities().add(entity);
		    return this;
		}
		
		public Configurer withCollectionReservedFieldNames(CollectionReservedFieldNames reserved) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
			context.setCollectionReservedFieldNames(reserved);
			return this;
		}

		public Configurer withRepository(@NonNull CRUDRepository repository) {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
		    context.setRepository(repository);
		    return this;
		}
		
		public Set<Class<?>> requires() {
			return context.requires();
		}
		
		public boolean accept(Class<?> required) {
			return this.requires()
					.stream()
					.anyMatch(required::isAssignableFrom);
		}
		
		public boolean accept(Object required) {
			return accept(required.getClass());
		}
		
		public GioscitoContext configure() {
			if(context.isClosed()) {
				throw new IllegalStateException("The context is alway configured");
			}
			
			return context.close();
		}
		
	}
	
}

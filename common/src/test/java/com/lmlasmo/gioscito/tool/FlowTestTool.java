package com.lmlasmo.gioscito.tool;

import java.util.LinkedHashSet;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMapBuilder;
import com.lmlasmo.gioscito.core.flow.CollectionOperationHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.CollectionOperationHandlerAssemblerBuilder;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducerAssembler;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssemblerBuilder;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.registration.DataValidatorRegistration;
import com.lmlasmo.gioscito.core.flow.registration.FilterRegistration;
import com.lmlasmo.gioscito.core.flow.registration.HookRegistration;
import com.lmlasmo.gioscito.core.flow.registration.InterceptorRegistration;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.core.util.Registration;
import com.lmlasmo.gioscito.flow.data.InMemoryCRUDRepository;

import lombok.Getter;

@Getter
public final class FlowTestTool {

	private CRUDRepository repository = new InMemoryCRUDRepository();

	private FilterFactoryRegistry filterRegistry = FilterFactoryRegistry.open();
	private InterceptorFactoryRegistry interceptorRegistry = InterceptorFactoryRegistry.open();
	private HookFactoryRegistry hookRegistry = HookFactoryRegistry.open();
	private DataValidatorFactoryRegistry validatorRegistry = DataValidatorFactoryRegistry.open();
	
	private boolean registed = false;

	public static Set<FilterRegistration> register(FilterFactoryRegistry registry, CRUDRepository repository) {
		ServiceLoader<FilterRegistration> loader = ServiceLoader.load(FilterRegistration.class);

		Set<FilterRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);

		registrations = registrations.stream()
				.filter(r -> {
					if(r instanceof AbstractRegistration re) {
						return re.getDenyNull().isEmpty() ||
								(re.getDenyNull().size() == 1 && re.getDenyNull().contains(CRUDRepository.class));
					}
					return true;
				})
				.collect(Collectors.toSet());
		
		registrations.forEach(r -> {
			r.add(registry);
			
			if(r.requires().contains(CRUDRepository.class)) {
				r.add(repository);
			}
		});

		return registrations;
	}

	public static Set<InterceptorRegistration> register(InterceptorFactoryRegistry registry, CRUDRepository repository) {
		ServiceLoader<InterceptorRegistration> loader = ServiceLoader.load(InterceptorRegistration.class);

		Set<InterceptorRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);

		registrations = registrations.stream()
				.filter(r -> {
					if(r instanceof AbstractRegistration re) {
						return re.getDenyNull().isEmpty() ||
								(re.getDenyNull().size() == 1 && re.getDenyNull().contains(CRUDRepository.class));
					}
					return true;
				})
				.collect(Collectors.toSet());
		
		registrations.forEach(r -> {
			r.add(registry);
			
			if(r.requires().contains(CRUDRepository.class)) {
				r.add(repository);
			}
		});
		
		return registrations;
	}

	public static Set<HookRegistration> register(HookFactoryRegistry registry, CRUDRepository repository) {
		ServiceLoader<HookRegistration> loader = ServiceLoader.load(HookRegistration.class);

		Set<HookRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);

		registrations = registrations.stream()
				.filter(r -> {
					if(r instanceof AbstractRegistration re) {
						return re.getDenyNull().isEmpty() ||
								(re.getDenyNull().size() == 1 && re.getDenyNull().contains(CRUDRepository.class));
					}
					return true;
				})
				.collect(Collectors.toSet());
		
		registrations.forEach(r -> {
			r.add(registry);
			
			if(r.requires().contains(CRUDRepository.class)) {
				r.add(repository);
			}
		});

		return registrations;
	}

	public static Set<DataValidatorRegistration> register(DataValidatorFactoryRegistry registry, CRUDRepository repository) {
		ServiceLoader<DataValidatorRegistration> loader = ServiceLoader.load(DataValidatorRegistration.class);

		Set<DataValidatorRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);

		registrations = registrations.stream()
				.filter(r -> {
					if(r instanceof AbstractRegistration re) {
						return re.getDenyNull().isEmpty() ||
								(re.getDenyNull().size() == 1 && re.getDenyNull().contains(CRUDRepository.class));
					}
					return true;
				})
				.collect(Collectors.toSet());
		
		registrations.forEach(r -> {
			r.add(registry);
			
			if(r.requires().contains(CRUDRepository.class)) {
				r.add(repository);
			}
		});

		return registrations;
	}

	public void register() {
		if(!registed) {
			register(filterRegistry, repository).forEach(Registration::register);
			register(interceptorRegistry, repository).forEach(Registration::register);
			register(hookRegistry, repository).forEach(Registration::register);
			register(validatorRegistry, repository).forEach(Registration::register);
			
			registed = true;
		}
	}

	public PsQueryProducerAssembler producer() {
		ContentTestTool contentTool = new ContentTestTool();
		contentTool.register();
		
		return new PsQueryProducerAssembler(
				Set.of(),
				contentTool.getParserRegistry()
		);
	}

	public CollectionDataValidatorAssembler validatorAssembler() {
		register();

		return CollectionDataValidatorAssemblerBuilder.newInstance()
				.with(validatorRegistry)
				.build();
	}
	
	public CollectionOperationHandlerAssembler operationAssembler(FullSchema schema) {
		return operationAssembler(schema, new ContentTestTool());
	}

	public CollectionOperationHandlerAssembler operationAssembler(FullSchema schema, ContentTestTool contentTestTool) {
		register();

		return CollectionOperationHandlerAssemblerBuilder.newInstance()
				.with(hookRegistry)
				.with(interceptorRegistry)
				.with(validatorAssembler())
				.with(contentTestTool.generator().generate(schema))
				.build();
	}
	
	public CollectionOperationExecutorMap executorMap(FullSchema schema) {
		return executorMap(schema, new ContentTestTool());
	}

	public CollectionOperationExecutorMap executorMap(FullSchema schema, ContentTestTool contentTestTool) {
		register();
		
		return CollectionOperationExecutorMapBuilder.newInstance()
				.with(filterRegistry)
				.with(producer())
				.with(operationAssembler(schema, contentTestTool))
				.build(schema, repository);
	}

}
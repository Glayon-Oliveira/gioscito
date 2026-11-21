package com.lmlasmo.gioscito.core.flow.data;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.flow.ReactivePublisher;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.ReactiveStream;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.ContentProcessor;
import com.lmlasmo.gioscito.core.flow.content.compiler.ContentProcessorGenerator;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.util.PreContentProcessing;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class CRUDService {

	@NonNull private String collectionName;
	@NonNull private CRUDRepository repository;
	@NonNull private ContentProcessor contentProcessor;	
	@NonNull private CollectionDataValidator dataValidator;
	private Map<CRUDOperationType, Set<InputInterceptor>> interceptors;
	@NonNull private Set<OnCreate> onCreate;
	@NonNull private Set<OnUpdate> onUpdate;
	@NonNull private Set<OnFind> onFind;
	@NonNull private Set<OnDelete> onDelete;	
	
	public ReactiveSingler<Content> save(Content content, SinglerContextBuilder builder) {
		return builder.build(content)
				.contextWriter(wctx -> wctx.put("collectionName", collectionName))
				.as(s -> intercept(CRUDOperationType.CREATE, true, s))
				.map(contentProcessor::process)
				.as(dataValidator::validate)
				.as(s -> intercept(CRUDOperationType.CREATE, false, s))
				.flatMap(c -> repository.save(collectionName, c))
				.as(this::onCreate);
	}
	
	public <T> ReactiveSingler<Content> updateById(String id, UpdateContent update, SinglerContextBuilder builder) {
		return builder.build(update)
				.contextWriter(wctx -> {
					wctx.put("id", id);
					wctx.put("collectionName", collectionName);
				})
				.as(s -> intercept(CRUDOperationType.UPDATE, true, s))
				.map(contentProcessor::process)
				.as(dataValidator::validate)
				.as(s -> intercept(CRUDOperationType.UPDATE, false, s))
				.flatMap(u -> repository.updateById(collectionName, id, u))
				.as(this::onUpdate);
	}
	
	public <T> ReactiveSingler<Long> update(PsQuery psQuery, UpdateContent update, SinglerContextBuilder builder) {
		return builder.build(update)
				.contextWriter(wctx -> {
					wctx.put("query", psQuery);
					wctx.put("collectionName", collectionName);
				})
				.as(s -> intercept(CRUDOperationType.UPDATE, true, s))
				.map(contentProcessor::process)
				.as(dataValidator::validate)
				.as(s -> intercept(CRUDOperationType.UPDATE, false, s))
				.flatMap(u -> repository.update(collectionName, psQuery, u))
				.as(this::onUpdate);
	}
	
	public ReactiveSingler<Long> delete(PsQuery psQuery, SinglerContextBuilder builder) {
		ReactiveSingler<ContentDefinition> singler = builder.empty();
		
		return singler
				.contextWriter(wctx -> {
					wctx.put("query", psQuery);
					wctx.put("collectionName", collectionName);
				})
				.as(s -> intercept(CRUDOperationType.DELETE, null, s))
				.then(repository.delete(collectionName, psQuery))
				.as(this::onDelete);
	}
	
	public ReactiveSingler<Long> deleteById(String id, SinglerContextBuilder builder) {
		ReactiveSingler<ContentDefinition> singler = builder.empty();
		
		return singler
				.contextWriter(wctx -> {
					wctx.put("id", id);
					wctx.put("collectionName", collectionName);
				})
				.as(s -> intercept(CRUDOperationType.DELETE, null, s))
				.then(repository.deleteById(collectionName, id))
				.as(this::onDelete);
	}
	
	public ReactiveSingler<Content> findById(String id, SinglerContextBuilder builder) {
		ReactiveSingler<ContentDefinition> singler = builder.empty();
		
		return singler
				.contextWriter(wctx -> {
					wctx.put("id", id);
					wctx.put("collectionName", collectionName);
				})
				.as(s -> intercept(CRUDOperationType.FIND, null, s))
				.then(repository.findById(collectionName, id))
				.as(this::onFind);
	}
	

	public ReactiveStream<Content> find(PsQuery psQuery, SinglerContextBuilder builder) {
		ReactiveSingler<ContentDefinition> singler = builder.empty();
		
		return singler
				.contextWriter(wctx -> {
					wctx.put("query", psQuery);
					wctx.put("collectionName", collectionName);
				})
				.as(s -> intercept(CRUDOperationType.FIND, null, s))
				.thenMany(repository.find(collectionName, psQuery))
				.as(this::onFind);
	}
	
	public ReactiveSingler<Boolean> exists(PsQuery psQuery, SinglerContextBuilder builder) {
		return repository.exists(collectionName, psQuery);
	}
	
	private <T extends ContentDefinition> ReactiveSingler<T> intercept(CRUDOperationType operation, Boolean preContentProcessing,
			ReactiveSingler<T> input) {
		
		ReactiveSingler<T> result = input;
		
		for(InputInterceptor interceptor: interceptors.get(operation)) {
			Boolean isPreContentProcessing = preContentProcessing != null
					? interceptor.getClass().isAnnotationPresent(PreContentProcessing.class)
					: null;
			
			if(isPreContentProcessing != null && isPreContentProcessing != preContentProcessing) {
		        continue;
		    }
			
			result = result.as(interceptor::intecept);
		}
		
		return result;	
	}
	
	private ReactiveSingler<Content> onCreate(ReactiveSingler<Content> singler) {
		ReactiveSingler<Content> result = singler;
		
		for(OnCreate create: onCreate) {
			result = create.on(result);
		}
		
		return result;
	}
	
	private <R> ReactiveSingler<R> onUpdate(ReactiveSingler<R> singler) {
		ReactiveSingler<R> result = singler;
		
		for(OnUpdate update: onUpdate) {
			result = update.on(result);
		}
		
		return result;
	}
	
	private ReactiveSingler<Long> onDelete(ReactiveSingler<Long> singler) {
		ReactiveSingler<Long> result = singler;
		
		for(OnDelete delete: onDelete) {
			result = delete.on(result);
		}
		
		return result;
	}
	
	private <U extends ReactivePublisher<Content>> U onFind(U publisher) {
		U result = publisher;
		
		for(OnFind find: onFind) {
			result = find.on(result);
		}
		
		return result;
	}

	
	public static CRUDService newInstance(@NonNull GioscitoContext context, @NonNull CollectionSchema collection) {
		return newInstance(context, collection, null);
	}
	
	public static CRUDService newInstance(@NonNull GioscitoContext context, @NonNull CollectionSchema collection, PipeStep step) {
		Map<CRUDOperationType, Set<InputInterceptor>> interceptorMap = createInterceptors(context, collection, step);
		
		Set<OnCreate> onCreate = createHooks(collection, context.getHookFactoryRegistry().getOnCreate());
		Set<OnUpdate> onUpdate = createHooks(collection, context.getHookFactoryRegistry().getOnUpdate());
		Set<OnFind> onFind = createHooks(collection, context.getHookFactoryRegistry().getOnFind());
		Set<OnDelete> onDelete = createHooks(collection, context.getHookFactoryRegistry().getOnDelete());		
		
		return new CRUDService(
				collection.getName(),
				context.getRepository(),
				new ContentProcessorGenerator(context).generate(collection),
				new CollectionDataValidatorAssembler(context).assemble(collection),
				interceptorMap,
				onCreate,
				onUpdate,
				onFind,
				onDelete
				);
	}
	
	private static <T> Set<T> createHooks(CollectionSchema collection, Set<? extends HookFactory<T>> factories) {
		return factories.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	private static Map<CRUDOperationType, Set<InputInterceptor>> createInterceptors(GioscitoContext context, CollectionSchema collection, PipeStep step) {
		Map<CRUDOperationType, Set<InputInterceptor>> interceptorMap = new HashMap<>();
		interceptorMap.put(CRUDOperationType.CREATE, new LinkedHashSet<>());
		interceptorMap.put(CRUDOperationType.UPDATE, new LinkedHashSet<>());
		interceptorMap.put(CRUDOperationType.FIND, new LinkedHashSet<>());
		interceptorMap.put(CRUDOperationType.DELETE, new LinkedHashSet<>());
		
		
		for(InputInterceptorFactory factory: context.getInterceptorFactoryRegistry().getInputFactories()) {
			if(!(factory.getClass().isAnnotationPresent(CRUDInterceptorFactory.class) && factory.supports(collection, step))) {
				continue;
			}
			
			CRUDInterceptorFactory annotation = factory.getClass().getAnnotation(CRUDInterceptorFactory.class);
			InputInterceptor interceptor = factory.create(collection, step);
			
			for(CRUDOperationType operation: annotation.value()) {
				interceptorMap.get(operation).add(interceptor);
			}
		}
		
		return interceptorMap;
	}
	
}

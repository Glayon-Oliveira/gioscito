package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.content.UnknownFieldVerifier;
import com.lmlasmo.gioscito.core.flow.crud.update.SetterUpdateContent.KeyOptions;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducer;
import com.lmlasmo.gioscito.core.flow.data.PsQueryUnknownFieldVerifier;
import com.lmlasmo.gioscito.core.flow.filter.FilterChain;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionOperationExecutor {

	@NonNull @Getter private String collectionName;
	@NonNull UnknownFieldVerifier unknownFieldVefirier;
	@NonNull PsQueryProducer queryProducer;
	@NonNull private CollectionOperationHandler operationHandler;
	@NonNull private FilterChain filterChain;
	
	public ReactiveSingler<Content> create(ReactiveSingler<Content> create) {
		return create
				.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.CREATE);
					ctx.put("collectionName", collectionName);
				})
				.as(filterChain::doFilter)
				.operation(c -> unknownFieldVefirier.verify(UnknownFieldVerifier.extractPaths(c)))
				.as(operationHandler::create);
	}
	
	public <T> ReactiveSingler<Long> update(ReactiveSingler<UpdateContent> update) {
		KeyOptions options = KeyOptions.options()
				.allowNestedArrayFields()
				.allowNestedSuperFields();
		
		return update
				.as(this::setQuery)
				.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.UPDATE);
					ctx.put("collectionName", collectionName);
				})
				.as(filterChain::doFilter)
				.operation(uc -> unknownFieldVefirier.verify(uc.pathSet(options)))
				.as(this::verifyQueryFields)
				.as(operationHandler::update);
	}
	
	public <T> ReactiveSingler<Content> updateById(String id, ReactiveSingler<UpdateContent> update) {
		KeyOptions options = KeyOptions.options()
				.allowNestedArrayFields()
				.allowNestedSuperFields();
		
		return update
				.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.UPDATE);
					ctx.put("id", id);
					ctx.put("collectionName", collectionName);
				})
				.as(filterChain::doFilter)
				.operation(uc -> unknownFieldVefirier.verify(uc.pathSet(options)))
				.as(operationHandler::updateById);
	}
	
	public ReactiveSingler<Long> delete(ReactiveSingler<Void> delete) {
		return delete
				.as(this::setQuery)
				.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.DELETE);
					ctx.put("collectionName", collectionName);
				})				
				.as(filterChain::doFilter)
				.as(this::verifyQueryFields)
				.as(operationHandler::delete);
	}
	
	public ReactiveSingler<Long> deleteById(ReactiveSingler<String> delete) {
		return delete
				.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.DELETE);
					ctx.put("collectionName", collectionName);
				})
				.as(filterChain::doFilter)
				.as(operationHandler::deleteById);
	}
	
	public ReactiveStream<Content> find(ReactiveSingler<Void> find) {
		return find
				.as(this::setQuery)
				.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.FIND);
					ctx.put("collectionName", collectionName);
				})
				.as(filterChain::doFilter)
				.as(this::verifyQueryFields)
				.toStream(operationHandler::find);
	}
	
	public ReactiveSingler<Content> findById(ReactiveSingler<String> find) {
		return find
				.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.FIND);
					ctx.put("collectionName", collectionName);
				})
				.as(filterChain::doFilter)
				.as(operationHandler::findById);
	}
	
	@SuppressWarnings("unchecked")
	private <R> ReactiveSingler<R> setQuery(ReactiveSingler<R> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.flatMap(c -> {
			return builder.inputMetadata(meta -> {
				return builder.build(c)
						.contextWriter(ctx -> ctx.put("query", queryProducer.produce(meta.getParams())));
			});
		}).ifEmpty(
			(ReactiveSingler<R>) builder.inputMetadata(meta -> {
				return builder.empty()
						.contextWriter(ctx -> ctx.put("query", queryProducer.produce(meta.getParams())));
			})
		);
	}
	
	private <U> ReactiveSingler<U> verifyQueryFields(ReactiveSingler<U> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.flatMap(c -> {
			return builder.context(ctx -> {
				PsQuery psQuery = (PsQuery) ctx.get("query");
				
				try {
					PsQueryUnknownFieldVerifier.verify(psQuery, unknownFieldVefirier);
					return builder.build(c);
				} catch (Exception e) {
					return builder.error(() -> e);
				}
			});
		});
	}
	
}

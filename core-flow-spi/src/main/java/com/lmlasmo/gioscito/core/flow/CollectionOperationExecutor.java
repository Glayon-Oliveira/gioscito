package com.lmlasmo.gioscito.core.flow;

import java.util.HashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.content.UnknownFieldVerifier;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.filter.FilterChain;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.security.SecurityFilterChain;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionOperationExecutor {

	@NonNull @Getter private String collectionName;
	@NonNull UnknownFieldVerifier unknownFieldVefirier;
	@NonNull private CollectionOperationHandler operationHandler;
	@NonNull private SecurityFilterChain securityFilterChain;
	@NonNull private FilterChain filterChain;
	
	public ReactiveSingler<Content> create(ReactiveSingler<Content> create) {
		return create.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.CREATE);
					ctx.put("collectionName", collectionName);
				})
				.as(securityFilterChain::doFilter)
				.operation(c -> unknownFieldVefirier.verify(c.getKeys()))
				.as(filterChain::doFilter)
				.as(operationHandler::create);
	}
	
	public ReactiveSingler<Long> update(ReactiveSingler<Content> update, PsQuery psQuery) {
		return update.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.UPDATE);
					ctx.put("query", psQuery);
					ctx.put("collectionName", collectionName);
				})
				.as(securityFilterChain::doFilter)
				.operation(c -> unknownFieldVefirier.verify(c.getKeys()))
				.as(this::verifyQueryFields)
				.as(filterChain::doFilter)
				.as(operationHandler::update);
	}
	
	public ReactiveSingler<Content> updateById(String id, ReactiveSingler<Content> update) {
		return update.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.UPDATE);
					ctx.put("id", id);
					ctx.put("collectionName", collectionName);
				})
				.as(securityFilterChain::doFilter)
				.operation(c -> unknownFieldVefirier.verify(c.toMap().keySet()))
				.as(this::verifyQueryFields)
				.as(filterChain::doFilter)
				.as(operationHandler::updateById);
	}
	
	public ReactiveSingler<Long> delete(ReactiveSingler<Void> delete) {
		return delete.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.UPDATE);
					ctx.put("collectionName", collectionName);
				})
				.as(securityFilterChain::doFilter)
				.as(this::verifyQueryFields)
				.as(filterChain::doFilter)
				.as(operationHandler::delete);
	}
	
	public ReactiveSingler<Long> deleteById(ReactiveSingler<String> delete) {
		return delete.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.UPDATE);
					ctx.put("collectionName", collectionName);
				})
				.as(securityFilterChain::doFilter)
				.as(this::verifyQueryFields)
				.as(filterChain::doFilter)
				.as(operationHandler::deleteById);
	}
	
	public ReactiveStream<Content> find(ReactiveSingler<Void> find) {
		return find.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.FIND);
					ctx.put("collectionName", collectionName);
				})
				.as(securityFilterChain::doFilter)
				.as(this::verifyQueryFields)
				.as(filterChain::doFilter)
				.toStream(operationHandler::find);
	}
	
	public ReactiveSingler<Content> findById(ReactiveSingler<String> find) {
		return find.contextWriter(ctx -> {
					ctx.put("crudOperation", CRUDOperationType.FIND);
					ctx.put("collectionName", collectionName);
				})
				.as(securityFilterChain::doFilter)
				.as(this::verifyQueryFields)
				.as(filterChain::doFilter)
				.as(operationHandler::findById);
	}
	
	private <U> ReactiveSingler<U> verifyQueryFields(ReactiveSingler<U> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.flatMap(c -> {
			return builder.context(ctx -> {
				PsQuery psQuery = (PsQuery) ctx.get("psQuery");
				
				try {
					verifyQueryFields(psQuery);
					return builder.build(c);
				} catch (Exception e) {
					return builder.error(() -> e);
				}
			});
		});
	}
	
	private void verifyQueryFields(PsQuery psQuery) {
		Set<String> keys = new HashSet<>();
		
		PsCriteria criteria = psQuery.getCriteria();
		
		keys.add(criteria.getKey());
		
		criteria.getAndCriteriaChain().stream()
		.map(PsCriteria::getKey)
		.forEach(keys::add);
		
		criteria.getOrCriteriaChain().stream()
		.map(PsCriteria::getKey)
		.forEach(keys::add);
		
		unknownFieldVefirier.verify(keys);
	}
	
}

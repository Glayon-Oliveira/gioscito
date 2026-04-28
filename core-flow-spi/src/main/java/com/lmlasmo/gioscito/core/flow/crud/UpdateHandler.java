package com.lmlasmo.gioscito.core.flow.crud;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.content.ContentProcessingStep;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilter;
import com.lmlasmo.gioscito.core.flow.crud.content.PreContentProcessing;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnUpdate;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.OutputInteceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.data.PsUpdate;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidator;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateHandler {
	
	@NonNull @Getter
	private String collectionName;
		
	@NonNull private ContentProcessingStep contentProcessing;
	@NonNull private Set<InputInteceptor> inputInteceptors;
	@NonNull private Set<OutputInteceptor> outputInteceptors;
	@NonNull private Set<OnUpdate> onUpdates;
	@NonNull private OutputFieldFilter outputFieldFilter;
	@NonNull private CollectionDataValidator dataValidator;
	@NonNull private CRUDRepository repository;	
	
	public ReactiveSingler<Long> update(ReactiveSingler<Content> content) {
		SinglerContextBuilder builder = content.getBuilder();
		
		return content.as(s -> {
			return builder.context(ctx -> {
				PsQuery query = (PsQuery) ctx.get("query");
				
				return content.as(c -> inputIntecept(c, true))
						.map(c -> contentProcessing.process(c))
						.as(dataValidator::validate)
						.as(c -> inputIntecept(c, false))
						.map(this::toPsUpdate)
						.flatMap(u -> repository.update(collectionName, query, u))
						.as(this::onUpdate)
						.as(this::outputIntecept);
			});
		});
	}
	
	public ReactiveSingler<Content> updateById(ReactiveSingler<Content> content) {
		SinglerContextBuilder builder = content.getBuilder();
		
		return content.as(s -> {
			return builder.context(ctx -> {
				String id = ctx.get("id").toString();
				
				return content.as(c -> inputIntecept(c, true))
						.map(c -> contentProcessing.process(c))
						.as(dataValidator::validate)
						.as(c -> inputIntecept(c, false))
						.map(this::toPsUpdate)
						.flatMap(u -> repository.updateById(collectionName, id, u))
						.as(outputFieldFilter::doFilter)
						.as(this::outputIntecept);
			});
		});
	}
	
	private PsUpdate toPsUpdate(Content content) {
		return new PsUpdate().setAll(content.toMap());
	}
	
	private ReactiveSingler<Content> inputIntecept(ReactiveSingler<Content> content, boolean preProcessing) {
		ReactiveSingler<Content> inteceptedContent = content;
		
		for(InputInteceptor inteceptor: inputInteceptors) {
			if(preProcessing &&!inteceptor.getClass().isAnnotationPresent(PreContentProcessing.class)) {
				continue;
			}
			
			inteceptedContent = inteceptedContent.as(inteceptor::intecept);
		}
		
		return inteceptedContent;
	}
	
	private <R> ReactiveSingler<R> outputIntecept(ReactiveSingler<R> content) {
		ReactiveSingler<R> inteceptedContent = content;
		
		for(OutputInteceptor inteceptor: outputInteceptors) {
			inteceptedContent = inteceptedContent.as(inteceptor::intecept);
		}
		
		return inteceptedContent;
	}
	
	private <R> ReactiveSingler<R> onUpdate(ReactiveSingler<R> singler) {
		ReactiveSingler<R> result = singler;
		
		for(OnUpdate on: onUpdates) {
			result = result.as(on::on);
		}
		
		return result;
	}
	
}

package com.lmlasmo.gioscito.schema.template;

import com.lmlasmo.gioscito.core.flow.PipeStepExecutor;
import com.lmlasmo.gioscito.core.flow.ReactivePublisher;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.ReactiveStream.StreamContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.data.CRUDService;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CRUDFindStepExecutor implements PipeStepExecutor {
	
	@NonNull private CRUDFindStep step;
	@NonNull private CRUDService service;
	
	@Override
	public String getName() {
		return step.getName();
	}

	@Override
	public PipeStepInput getInput() {
		return step.getInput();
	}

	@Override
	public PipeStepOutput getOutput() {
		return step.getOutput();
	}

	@Override
	public ReactivePublisher<? extends ContentDefinition> exec(ReactivePublisher<? extends ContentDefinition> publisher) {
		if(publisher instanceof ReactiveSingler<?> singler) {
			SinglerContextBuilder singlerBuilder = singler.getBuilder();
			StreamContextBuilder streamBuilder = singler.getStreamBuilder();
			
			if(this.step.isUsingQuery()) {
				return singler.thenMany(streamBuilder.context(ctx -> {
						PsQuery query = (PsQuery) ctx.getOrDefault("query", PsQuery.empty());
						
						return this.service.find(query, singlerBuilder)
								.ifEmpty(streamBuilder.status(200));
					}));
			}else if(this.step.isUsingId()) {
				return singler.then(singlerBuilder.context(ctx -> {
					Object id = ctx.get("id");
					
					if(id == null) {
						return singlerBuilder.empty();
					}
					
					ReactiveSingler<Content> result = this.service.findById(id.toString(), singlerBuilder);
					
					if(step.isErrorWhenNotFound()) {
						result = result.ifEmpty(singler.getBuilder().error(404,
									"Not found entity of '%s' by id ''"
									.formatted(getInput().getDataReference(), id.toString()))
									);
					}
					
					return result;
				}));
			}
			
			throw new RuntimeException("The query or id is expected");
		}
		
		throw new IllegalArgumentException("The singler flow is expected");
	}

}

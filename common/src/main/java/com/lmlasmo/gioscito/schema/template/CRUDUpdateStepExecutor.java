package com.lmlasmo.gioscito.schema.template;

import com.lmlasmo.gioscito.core.flow.PipeStepExecutor;
import com.lmlasmo.gioscito.core.flow.ReactivePublisher;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.data.CRUDService;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CRUDUpdateStepExecutor implements PipeStepExecutor {
	
	@NonNull private CRUDUpdateStep step;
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
			SinglerContextBuilder builder = singler.getBuilder();
			
			if(this.step.isUsingQuery()) {
				return singler.flatMap(c -> {
					return builder.context(ctx -> {
						UpdateContent update = (UpdateContent) c;
						PsQuery query = (PsQuery) ctx.get("query");
						
						if(query == null) {
							return builder.empty();
						}
						
						return this.service.update(query, update, builder)
								.then(builder.empty());
					});
				});
			}else if(this.step.isUsingId()) {
				return singler.flatMap(c -> {
					return builder.context(ctx -> {
						UpdateContent update = (UpdateContent) c;
						Object id = ctx.get("id");
						
						if(id == null) {
							return builder.empty();
						}
						
						ReactiveSingler<Content> result = this.service.updateById(id.toString(), update, builder);
						
						if(step.isErrorWhenNotFound()) {
							result = result.ifEmpty(singler.getBuilder().error(404,
										"Not found entity of '%s' by id ''"
										.formatted(getInput().getDataReference(), id.toString()))
										);
						}
						
						return result;
					});
				});
			}
			
			throw new RuntimeException("The query or id is expected");
		}
		
		throw new IllegalArgumentException("The singler flow is expected");
	}

}

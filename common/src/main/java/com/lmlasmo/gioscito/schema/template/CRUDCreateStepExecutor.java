package com.lmlasmo.gioscito.schema.template;

import com.lmlasmo.gioscito.core.flow.PipeStepExecutor;
import com.lmlasmo.gioscito.core.flow.ReactivePublisher;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.ReactiveStream;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.data.CRUDService;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CRUDCreateStepExecutor implements PipeStepExecutor {
	
	@NonNull private CRUDCreateStep step;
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

	@SuppressWarnings("unchecked")
	@Override
	public ReactivePublisher<? extends ContentDefinition> exec(ReactivePublisher<? extends ContentDefinition> publisher) {
		int status = 201;
		
		if(publisher instanceof ReactiveSingler<?> singler) {
			SinglerContextBuilder builder = singler.getBuilder();
			
			return singler.flatMap(c -> {
				Content content = (Content) c;
				
				return this.service.save(content, singler.getBuilder())
						.flatMap(sc -> builder.status(status, builder.build(sc)))
						.ifEmpty(builder.status(status));
			});
		}else {
			ReactiveStream<ContentDefinition> stream = (ReactiveStream<ContentDefinition>) publisher;
			SinglerContextBuilder builder = stream.getSinglerBuilder();
			
			return stream
					.flatMap(c -> this.service.save((Content) c, stream.getSinglerBuilder()))
					.flatMap(c -> stream.getBuilder().status(status, builder.build(c)))
					.ifEmpty(stream.getBuilder().status(status));
		}
	}

}

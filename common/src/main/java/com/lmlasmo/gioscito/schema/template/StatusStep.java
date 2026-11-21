package com.lmlasmo.gioscito.schema.template;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.FlowException;
import com.lmlasmo.gioscito.core.flow.PipeStepExecutor;
import com.lmlasmo.gioscito.core.flow.ReactivePublisher;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveStream;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.ReactiveStream.StreamContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;

@Getter
@AllArgsConstructor
public class StatusStep implements PipeStep, PipeStepExecutor {

	private final String templateName =  "STATUS";
	@NonNull private String name;
	@NonNull private PipeStepInput input;
	@NonNull private PipeStepOutput output;
	private Integer status;
	private Integer emptyStatus;
	private Integer errorStatus;
	
	@Override
	public ReactivePublisher<? extends ContentDefinition> exec(ReactivePublisher<? extends ContentDefinition> publisher) {
		if(publisher instanceof ReactiveSingler) {
			ReactiveSingler<? extends ContentDefinition> singler = (ReactiveSingler<? extends ContentDefinition>) publisher;
			SinglerContextBuilder builder = singler.getBuilder();
			
			if(status != null) {
				singler = singler.flatMap(c -> builder.status(status, builder.build(c)));
			}
			
			if(emptyStatus != null) {
				singler = singler.ifEmpty(builder.status(emptyStatus));
			}
			
			if(errorStatus != null) {
				singler = singler
						.onErrorResume(th -> {
							if(th instanceof FlowException ex) {
								return builder.error(errorStatus, ex.getMessage(), ex.getProperties());
							}
						
							return builder.error(errorStatus, th.getMessage(), Set.of());
						});
			}
			
			return singler;
		}else {
			ReactiveStream<? extends ContentDefinition> stream = (ReactiveStream<? extends ContentDefinition>) publisher;
			SinglerContextBuilder singlerBuilder = stream.getSinglerBuilder();
			StreamContextBuilder streamBuilder = stream.getBuilder();
			
			if(status != null) {
				stream = stream.flatMap(c -> singlerBuilder.status(status, singlerBuilder.build(c)));
			}
			
			if(emptyStatus != null) {
				stream = stream.ifEmpty(streamBuilder.status(emptyStatus));
			}
			
			if(errorStatus != null) {
				stream = stream
						.onErrorResume(th -> {
							if(th instanceof FlowException ex) {
								return streamBuilder.error(errorStatus, ex.getMessage(), ex.getProperties());
							}
							
							return streamBuilder.error(() -> new FlowException(errorStatus, th.getMessage(), Set.of()));
						});
			}
			
			return stream;
		}
	}

}

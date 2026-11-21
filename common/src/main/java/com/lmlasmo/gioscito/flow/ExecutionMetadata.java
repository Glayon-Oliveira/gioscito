package com.lmlasmo.gioscito.flow;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.OutputMetadata;
import com.lmlasmo.gioscito.core.flow.ReactiveContext;
import com.lmlasmo.gioscito.util.ParametizedType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ExecutionMetadata {

	private Object value;

	private ReactiveContext context;
	private InputMetadata inputMetadata;
	private OutputMetadata outputMetadata;

	private Throwable error;
	
	public static ExecutionMetadata newInstance(Object value) {
		ExecutionMetadata metadata = new ExecutionMetadata(
				value,
				new ReactiveContext(),
				new InputMetadata(null, null, Map.of(), Map.of()),
				new OutputMetadata(),
				null
				);
		
		return metadata;
	}
	
	public static ExecutionMetadata newInstance(Object value, String[] command, String method) {
		ExecutionMetadata metadata = new ExecutionMetadata(
				value,
				new ReactiveContext(),
				new InputMetadata(Arrays.asList(command), method, Map.of(), Map.of()),
				new OutputMetadata(),
				null
				);
		
		return metadata;
	}
	
	public static ExecutionMetadata empty() {
		ExecutionMetadata metadata = new ExecutionMetadata(
				null,
				new ReactiveContext(),
				new InputMetadata(null, null, Map.of(), Map.of()),
				new OutputMetadata(),
				null
				);
		
		return metadata;
	}
	
	public static ExecutionMetadata empty(String[] command, String method) {
		ExecutionMetadata metadata = new ExecutionMetadata(
				null,
				new ReactiveContext(),
				new InputMetadata(Arrays.asList(command), method, Map.of(), Map.of()),
				new OutputMetadata(),
				null
				);
		
		return metadata;
	}
	
	public static ExecutionMetadata empty(List<String> command, String method) {
		ExecutionMetadata metadata = new ExecutionMetadata(
				null,
				new ReactiveContext(),
				new InputMetadata(command, method, Map.of(), Map.of()),
				new OutputMetadata(),
				null
				);
		
		return metadata;
	}

	@SuppressWarnings("unchecked")
	public <R> R getValue(ParametizedType<R> type) {
		return (R) value;
	}
	
	public ExecutionMetadata setErrorIfNull(Throwable error) {
		if(this.error == null) {
			this.error = error; 
		}
		
		return this;
	}

	public ExecutionMetadata merge(ExecutionMetadata metadata) {
		this.value = metadata.getValue();

		setErrorIfNull(metadata.error);
		mergeOutput(metadata.getOutputMetadata());
		mergeContext(metadata.getContext());

		return this;
	}
	
	public ExecutionMetadata mergeOutput(OutputMetadata output) {
		output.getHeaders().forEach((k, v) -> {
			Map<String, Object> headers = this.getOutputMetadata().getHeaders();

			if(headers.containsKey(k)) {
				headers.replace(k, v);
			}else {
				headers.put(k, v);
			}
		});
		
		if(output.getStatus() != null) {
			this.getOutputMetadata().setStatus(output.getStatus());
		}
		
		return this;
	}

	public ExecutionMetadata mergeContext(ReactiveContext context) {
		context.forEach((k, v) -> {
			if (this.context.containsKey(k)) {
				this.context.replace(k, v);
			} else {
				this.context.put(k, v);
			}
		});
		
		return this;
	}
	
}
package com.lmlasmo.gioscito.publisher;

import lombok.Getter;

public class ExecutionPipeException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	@Getter
	private ExecutionMetadata metadata;
	
	public ExecutionPipeException(Throwable cause) {
		super(cause);
	}
	
	public ExecutionPipeException(Throwable cause, ExecutionMetadata metadata) {
		super(cause);
		this.metadata = metadata;
	}

}

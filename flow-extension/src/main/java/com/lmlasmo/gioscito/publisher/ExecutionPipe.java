package com.lmlasmo.gioscito.publisher;

@FunctionalInterface
public interface ExecutionPipe {

	public ExecutionMetadata apply(ExecutionMetadata meta);
	
	default ExecutionMetadata applySafe(ExecutionMetadata meta) {
		try {
			meta = apply(meta);
			return meta;
		}catch(ExecutionPipeException e) {
			ExecutionMetadata metadata = (e.getMetadata() != null) ? e.getMetadata() : meta;
			
			metadata.setErrorIfNull(e.getCause());
			
			return metadata;
		}catch (Exception e) {
			throw new ExecutionPipeException(e, meta);
		}
	}
	
}

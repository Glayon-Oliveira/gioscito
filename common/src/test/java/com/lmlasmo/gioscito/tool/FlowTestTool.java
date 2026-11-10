package com.lmlasmo.gioscito.tool;

import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorAssembler;
import com.lmlasmo.gioscito.core.flow.CollectionOperationHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducerAssembler;
import com.lmlasmo.gioscito.core.schema.FullSchema;

import lombok.Getter;

@Getter
public final class FlowTestTool {

	public static PsQueryProducerAssembler producer() {
		return new PsQueryProducerAssembler(ContextTestTool.CONTEXT);
	}

	public static CollectionOperationHandlerAssembler operationAssembler(FullSchema schema) {
		return new CollectionOperationHandlerAssembler(ContextTestTool.CONTEXT);
	}
	
	public static CollectionOperationExecutorMap executorMap(FullSchema schema) {
		return new CollectionOperationExecutorAssembler(ContextTestTool.CONTEXT).assembler(schema);
	}

}
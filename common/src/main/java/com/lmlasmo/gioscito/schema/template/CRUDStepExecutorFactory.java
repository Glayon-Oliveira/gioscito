package com.lmlasmo.gioscito.schema.template;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.SchemaProvider;
import com.lmlasmo.gioscito.core.WithContext;
import com.lmlasmo.gioscito.core.flow.PipeStepExecutor;
import com.lmlasmo.gioscito.core.flow.PipeStepExecutorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDService;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;

public class CRUDStepExecutorFactory implements PipeStepExecutorFactory, WithContext {
	
	private GioscitoContext context;
	private SchemaProvider schemaProvider;
	
	@Override
	public void setContext(GioscitoContext context) {
		this.context = context;
		this.schemaProvider = context.getSchemaProvider();
	}

	@Override
	public String getTemplateName() {
		return "CRUD";
	}

	@Override
	public PipeStepExecutor create(PipeStep step) {
		CollectionSchema collection = schemaProvider.get()
				.getCollections()
				.stream()
				.filter(c -> c.getName().equals(step.getInput().getDataReference()))
				.findFirst()
				.get();
		
		CRUDService service = CRUDService.newInstance(context, collection, step);
		
		if(step instanceof CRUDCreateStep createStep) {
			return new CRUDCreateStepExecutor(createStep, service);
		}else if(step instanceof CRUDUpdateStep updateStep) {
			return new CRUDUpdateStepExecutor(updateStep, service);
		}else if(step instanceof CRUDFindStep findStep) {
			return new CRUDFindStepExecutor(findStep, service);
		}else if(step instanceof CRUDDeleteStep deleteStep) {
			return new CRUDDeleteStepExecutor(deleteStep, service);
		}
		
		throw new IllegalStateException("Step not accepted");
	}

}

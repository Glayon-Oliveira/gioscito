package com.lmlasmo.gioscito.schema.template;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;
import com.lmlasmo.gioscito.core.schema.PipeStepProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;

@Getter
@AllArgsConstructor
public class CRUDDeleteStep implements PipeStep {

	@NonNull private String name;
	private boolean usingQuery;
	private boolean usingId;
	private boolean errorWhenNotFound;
	@NonNull private PipeStepInput input;
	@NonNull private PipeStepOutput output;
	
	@Override
	public String getTemplateName() {
		return "CRUD";
	}

	@Override
	public Set<PipeStepProperty> getProperties() {
		return Set.of();
	}
	
}

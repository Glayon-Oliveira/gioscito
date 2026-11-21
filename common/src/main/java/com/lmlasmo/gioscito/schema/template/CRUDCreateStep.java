package com.lmlasmo.gioscito.schema.template;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;
import com.lmlasmo.gioscito.core.schema.PipeStepProperty;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CRUDCreateStep implements PipeStep {

	@NonNull private String name;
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

package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class StepTemplateRegistry extends CloseableRegistry {

	public Set<StepTemplate> getTemplates() {
		return super.get(StepTemplate.class);
	}
	
	public StepTemplateRegistry addTemplate(StepTemplate template) {
		super.add(template, StepTemplate.class);
		return this;
	}
	
}

package com.lmlasmo.gioscito.core.flow.data.validation;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CollectionDataValidatorAssemblerBuilder {

	private DataValidatorFactoryRegistry registry;
	
	public static CollectionDataValidatorAssemblerBuilder newInstance() {
		return new CollectionDataValidatorAssemblerBuilder()
				.with(DataValidatorFactoryRegistry.open());
	}
	
	public CollectionDataValidatorAssemblerBuilder with(DataValidatorFactoryRegistry registry) {
		this.registry = registry;
		return this;
	}
	
	public CollectionDataValidatorAssembler build() {
		if(!registry.isClosed()) registry.close();
		
		FieldDataValidatorResolver fieldResolver = new FieldDataValidatorResolver(registry);
		
		return new CollectionDataValidatorAssembler(fieldResolver);
	}
	
}

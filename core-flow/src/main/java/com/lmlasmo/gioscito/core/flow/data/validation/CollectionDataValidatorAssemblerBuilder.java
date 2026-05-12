package com.lmlasmo.gioscito.core.flow.data.validation;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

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
		CloseableRegistry.closeAllIfOpen(registry);
		
		FieldDataValidatorResolver fieldResolver = new FieldDataValidatorResolver(registry);
		
		return new CollectionDataValidatorAssembler(fieldResolver);
	}
	
}

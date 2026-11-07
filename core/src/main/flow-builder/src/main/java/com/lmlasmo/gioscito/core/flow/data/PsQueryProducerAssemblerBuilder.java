package com.lmlasmo.gioscito.core.flow.data;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.SystemField;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PsQueryProducerAssemblerBuilder {

	private FieldContentParserFactoryRegistry parserRegistry;
	private Set<SystemField> systemFields;
	
	public static PsQueryProducerAssemblerBuilder newInstance() {
		return new PsQueryProducerAssemblerBuilder()
				.with(FieldContentParserFactoryRegistry.open())
				.with(Set.of());
	}
	
	public PsQueryProducerAssemblerBuilder with(FieldContentParserFactoryRegistry registry) {
		this.parserRegistry = registry;
		return this;
	}
	
	public PsQueryProducerAssemblerBuilder with(Set<SystemField> systemFields) {
		this.systemFields = systemFields;
		return this;
	}
	
	public PsQueryProducerAssembler build() {
		CloseableRegistry.closeAllIfOpen(parserRegistry);
		
		return new PsQueryProducerAssembler(systemFields, parserRegistry);
	}
	
}

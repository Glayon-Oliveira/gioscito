package com.lmlasmo.gioscito.spring.config;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.CollectionReservedFieldNames;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.SystemField;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaGenerator;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaLoader;
import com.lmlasmo.gioscito.schema.compiler.YAMLSchemaLoader;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration
public class FullSchemaConfiguration {
	
	@Bean
	public SchemaLoader schemaLoader() {
		return new YAMLSchemaLoader();
	}
	
	@Bean
	public CollectionReservedFieldNames reservedFieldNames(Set<SystemField> fields) {
		return new CollectionReservedFieldNames(fields);
	}
	
	@Bean
	public SchemaGenerator schemaGenerator(SchemaLoader loader, GioscitoContext context) {
		return new SchemaGenerator(loader, context);
	}
	
	@Bean
	public FullSchema fullSchema(@Value("${gioscito.schema.location}") String schemaLocation,
			ResourceLoader resourceLoader,
			SchemaGenerator generator) throws IOException {
		
		Resource resource = Stream.of("file:", "classpath:").anyMatch(schemaLocation::startsWith)
								? resourceLoader.getResource(schemaLocation)
								: resourceLoader.getResource("file:" + schemaLocation);
		
		return generator.generate(resource.getInputStream());
	}
	
}

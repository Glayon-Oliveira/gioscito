package com.lmlasmo.gioscito.spring.config;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import com.lmlasmo.gioscito.core.schema.compiler.SchemaGenerator;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaGeneratorBuilder;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaLoader;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.system.SystemField;
import com.lmlasmo.gioscito.schema.compiler.YAMLSchemaLoader;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration
@DependsOn("registryBootstrap")
public class FullSchemaConfiguration {
	
	private FieldParserRegistry fieldParserRegistry;
	private ResourceComponentParserRegistry resourceParserRegistry;
	private ComponentValidatorRegistry validatorRegistry;
	private ComponentTransformerRegistry transformerRegistry;
	
	@Bean
	public SchemaLoader schemaLoader() {
		return new YAMLSchemaLoader();
	}
	
	@Bean
	public SchemaGenerator schemaGenerator(SchemaLoader loader, Set<SystemField> fields) {
		Set<String> reservedFields = fields.stream()
				.map(SystemField::getName)
				.collect(Collectors.toSet());
		
		SchemaGeneratorBuilder builder = SchemaGeneratorBuilder.newInstance(loader)
				.withLoader(loader)
				.withReservedTopFieldNames(reservedFields);
		
			builder.withRegistry(fieldParserRegistry);
			builder.withRegistry(validatorRegistry);
			builder.withRegistry(transformerRegistry);
			builder.withRegistry(resourceParserRegistry);
		
		return builder.build();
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

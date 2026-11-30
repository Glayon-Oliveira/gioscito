package com.lmlasmo.gioscito.spring.config;

import org.bson.UuidRepresentation;
import org.springframework.boot.mongodb.autoconfigure.MongoClientSettingsBuilderCustomizer;
import org.springframework.boot.mongodb.autoconfigure.MongoProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;

@Configuration
@Profile("!inMemoryData")
@AllArgsConstructor
public class MongoClientConfiguration {

	private MongoProperties props;
	
	@PostConstruct
	void init() {
		if(props.getRepresentation().getUuid() == UuidRepresentation.UNSPECIFIED) {
			props.getRepresentation().setUuid(UuidRepresentation.STANDARD);
		}
	}
	
	@Bean
	public MongoClientSettingsBuilderCustomizer builderCustomizer() {
		return builder -> builder.uuidRepresentation(props.getRepresentation().getUuid());
	}
	
}

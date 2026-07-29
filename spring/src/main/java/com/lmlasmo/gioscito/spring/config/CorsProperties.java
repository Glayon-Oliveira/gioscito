package com.lmlasmo.gioscito.spring.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@Data
@ConfigurationProperties(prefix = "gioscito.cors")
public class CorsProperties {

	private List<String> allowedOrigins = List.of();
    private List<String> allowedMethods = List.of();
    private List<String> allowedHeaders = List.of();
    private List<String> exposedHeaders = List.of();
    private boolean allowCredentials;
    private long maxAge = 1800;
	
}

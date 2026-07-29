package com.lmlasmo.gioscito.spring.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
@EnableConfigurationProperties(CorsProperties.class)
public class CorsConfig {

	@Bean
	public CorsWebFilter corsWebFilter(CorsProperties properties) {
		CorsConfiguration conf = new CorsConfiguration();
		conf.setAllowedOrigins(properties.getAllowedOrigins());
		conf.setAllowedMethods(properties.getAllowedMethods());
		conf.setAllowedHeaders(properties.getAllowedHeaders());
		conf.setExposedHeaders(properties.getExposedHeaders());
		conf.setAllowCredentials(properties.isAllowCredentials());
		conf.setMaxAge(properties.getMaxAge());
		
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", conf);
		
		return new CorsWebFilter(source);
	}
	
}

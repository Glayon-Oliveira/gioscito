package com.lmlasmo.gioscito.spring.config;

import java.util.Collection;

import org.springframework.context.annotation.Configuration;

import com.lmlasmo.gioscito.core.util.Registration;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration("registryBootstrap")
public class RegistryBootstrap {

	private Collection<Registration> registrations;
	
	@PostConstruct
	public void registry() {
		registrations.forEach(Registration::register);
	}
	
}

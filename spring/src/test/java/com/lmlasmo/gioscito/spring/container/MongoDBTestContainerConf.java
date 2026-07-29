package com.lmlasmo.gioscito.spring.container;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

@Testcontainers
public class MongoDBTestContainerConf {
	
	@Container
	static MongoDBContainer container = new MongoDBContainer("mongo:4.4");
			
	@Bean(destroyMethod = "stop")
	@ServiceConnection
	public MongoDBContainer mongoDBContainer() {
		return container;
	}
	
}

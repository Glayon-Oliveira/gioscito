package com.lmlasmo.gioscito;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.context.ActiveProfiles;

import com.lmlasmo.gioscito.spring.data.InMemoryCRUDRepository;

@SpringBootTest
@AutoConfigureWebTestClient
@TestInstance(Lifecycle.PER_CLASS)
@ActiveProfiles({"test", "inMemoryData"})
public class GioscitoApplicationWithInMemoryDataTest extends GioscitoApplicationTest {

	@Autowired InMemoryCRUDRepository repository;
	
	@BeforeAll
	@AfterEach
	@Override	
	protected void clean() {
		repository.clear();
	}
	
}

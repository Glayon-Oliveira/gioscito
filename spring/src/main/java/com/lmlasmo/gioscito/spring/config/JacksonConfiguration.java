package com.lmlasmo.gioscito.spring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.UnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;

import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.module.SimpleModule;

@Configuration
public class JacksonConfiguration {

	@Bean
    public JacksonModule contentModule() {
        SimpleModule module = new SimpleModule();

        module.addSerializer(Content.class, new ContentSerializer());
        module.addDeserializer(SetterElement.class, new SetterElementDeserializer());
        module.addDeserializer(UnsetterElement.class, new UnsetterElementDeserializer());
        module.addDeserializer(UpdateContent.class, new UpdateContentDeserializer());

        return module;
    }
	
}

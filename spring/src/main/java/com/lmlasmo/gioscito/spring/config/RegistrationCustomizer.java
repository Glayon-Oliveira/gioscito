package com.lmlasmo.gioscito.spring.config;

import java.util.function.Consumer;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

public interface RegistrationCustomizer extends Consumer<CloseableRegistry> {}

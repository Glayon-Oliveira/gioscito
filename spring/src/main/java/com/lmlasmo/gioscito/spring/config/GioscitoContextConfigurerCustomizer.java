package com.lmlasmo.gioscito.spring.config;

import java.util.function.Consumer;

import com.lmlasmo.gioscito.core.GioscitoContext;

public interface GioscitoContextConfigurerCustomizer extends Consumer<GioscitoContext.Configurer> {}

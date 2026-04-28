package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

/**
 * Representa o erro de um parser, composto por um nome e uma mensagem.
 */
@Getter
@RequiredArgsConstructor
public class ComponentParserError {

	/*
	 * Nome do erro
	 */
	@NonNull private String name;
	
	/*
	 * Mensagem do erro.
	 */
	@NonNull private String message;
	
	/**
	 * Erro associado como causa.
	 *
	 * <p>
	 * Representa um erro anterior relacionado a este erro.
	 * </p>
	 */
	private ComponentParserError error;
	
	/**
	 * Cria um erro com uma causa associada.
	 */
	public ComponentParserError(String name, String message, @NonNull ComponentParserError error) {
		this(name, message);
		this.error = error;
	}
	
}

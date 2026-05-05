package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import lombok.Getter;
import lombok.NonNull;

/**
 * Guarda o resultado de um parser, que pode ser um valor ou um erro.
 *
 * @param <T> tipo do valor resultante
 */
@Getter
public abstract class ComponentParserResult<T> {

	/**
	 * Valor resultante de um parser bem-sucedido.
	 */
	private T value;
	
	/**
	 * Erro resultante de um parser malsucedido.
	 */
	private ComponentParserError error;
	
	/**
	 * Cria um resultado de parse bem-sucedido.
	 */
	public ComponentParserResult(@NonNull T value) {
		this.value = value;
	}
	
	/**
	 * Cria um resultado de parse malsucedido.
	 */
	public ComponentParserResult(@NonNull ComponentParserError error) {
		this.error = error;
	}
	
	/**
	 * Verifica se o resultado representa um parse bem-sucedido.
	 */
	public boolean isSuccessful() {
		return error == null;
	}
	
	/**
	 * Verifica se o resultado representa um parse malsucedido.
	 */
	public boolean isFailure() {
		return !isSuccessful();
	}
	
}

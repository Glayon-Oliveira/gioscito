package com.lmlasmo.gioscito.spring.resources.advice;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.lmlasmo.gioscito.core.flow.ErrorProperty;
import com.lmlasmo.gioscito.core.flow.FlowException;
import com.lmlasmo.gioscito.core.flow.content.ContentParserException;
import com.lmlasmo.gioscito.core.flow.content.ContentValidationException;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.UnknownFieldsException;
import com.lmlasmo.gioscito.core.flow.content.update.NestedArrayOperationException;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidationException;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MainRestAdviceController {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(MainRestAdviceController.class);
	
	@ExceptionHandler(Exception.class)
	@ResponseStatus(code = HttpStatus.INTERNAL_SERVER_ERROR)
	public ProblemDetail webInput(Exception e) {
		LOGGER.error(e.getMessage(), e);
		
		return new ProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	@ExceptionHandler(FlowException.class)
	public ProblemDetail flowException(FlowException ex) {
		if(ex.getHttpStatus() == 500) {
			return webInput(ex);
		}
		
		Map<String, Object> properties = new HashMap<>();
		
		for(ErrorProperty error: ex.getProperties()) {
			if(error.getName().equals("timestamp")) {
				continue;
			}
			
			properties.put(error.getName(), error.getValue());
		}
		
		return new ProblemDetail(
				HttpStatus.valueOf(ex.getHttpStatus()),
				ex.getMessage(),
				properties
				);
	}

	@ExceptionHandler(UnknownFieldsException.class)
	@ResponseStatus(code = HttpStatus.BAD_REQUEST)
	public ProblemDetail unknownFields(UnknownFieldsException e) {
		return new ProblemDetail(
				HttpStatus.CONFLICT,
				"Found unknown fields",
				Map.of("unknown_fields", e.getUnknownFields())
				);
	}
	
	@ExceptionHandler(ContentParserException.class)
	@ResponseStatus(code = HttpStatus.BAD_REQUEST)
	public ProblemDetail contentParser(ContentParserException e) {
		Map<String, Object> me = new HashMap<>();
		
		e.getFieldsErrors().forEach((f, er) -> {
			Set<String> errors = er.stream()
					.map(ParserError::getMessage)
					.collect(Collectors.toSet());
			
			me.put(f, errors);
		});
		
		return new ProblemDetail(HttpStatus.CONFLICT, "Parser failed", Map.of("errors", me));
	}
	
	@ExceptionHandler(ContentValidationException.class)
	@ResponseStatus(code = HttpStatus.BAD_REQUEST)
	public ProblemDetail contentValidation(ContentValidationException e) {
		Map<String, Set<String>> me = new HashMap<>();
		
		e.getFailedResults()
		.stream()
		.flatMap(r -> r.getErrors().stream())
		.forEach(er -> 
			me.computeIfAbsent(er.getName(), k -> new HashSet<>())
			.add(er.getMessage())
		);
		
		return new ProblemDetail(HttpStatus.CONFLICT, "Validation failed", Map.of("errors", me));
	}
	
	@ExceptionHandler(DataValidationException.class)
	@ResponseStatus(code = HttpStatus.CONFLICT)
	public ProblemDetail dataValidation(DataValidationException e) {
		Map<String, Object> me = new HashMap<>();
		
		e.getErrors()
		.forEach(er -> me.put(er.getName(), er.getMessage()));
		
		return new ProblemDetail(HttpStatus.CONFLICT, "Validation failed", Map.of("errors", me));
	}
	
	@ExceptionHandler(NestedArrayOperationException.class)
	@ResponseStatus(code = HttpStatus.BAD_REQUEST)
	public ProblemDetail arrayOperation(NestedArrayOperationException e) {
		return new ProblemDetail(HttpStatus.BAD_REQUEST, e.getMessage());
	}
	
}

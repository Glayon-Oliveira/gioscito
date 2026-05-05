package com.lmlasmo.gioscito.core.content.model;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ParserError {

	@NonNull private String field;
	@NonNull private String message;
	
}

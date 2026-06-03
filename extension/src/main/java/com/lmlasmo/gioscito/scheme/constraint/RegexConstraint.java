package com.lmlasmo.gioscito.scheme.constraint;

import java.util.regex.Pattern;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class RegexConstraint implements FieldConstraint {

	private final String name = "regex";
	
	@NonNull private Pattern pattern;
	private String message;
	
	public RegexConstraint(Pattern pattern, String message) {
		this(pattern);
		this.message = message;
	}
	
}

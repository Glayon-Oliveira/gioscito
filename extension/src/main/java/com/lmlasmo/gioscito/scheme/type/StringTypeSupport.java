package com.lmlasmo.gioscito.scheme.type;

import com.lmlasmo.gioscito.scheme.type.support.StringContentParserFactory;
import com.lmlasmo.gioscito.scheme.type.support.StringTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StringTypeSupport {
	
	public static StringTypeParser typeParser() {
		return new StringTypeParser();
	}
	
	public static StringContentParserFactory contentParserFactory() {
		return new StringContentParserFactory();
	}
	
}
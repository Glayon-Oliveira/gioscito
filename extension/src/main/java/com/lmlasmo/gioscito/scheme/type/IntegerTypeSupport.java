package com.lmlasmo.gioscito.scheme.type;

import com.lmlasmo.gioscito.scheme.type.support.IntegerContentParserFactory;
import com.lmlasmo.gioscito.scheme.type.support.IntegerTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IntegerTypeSupport {
	
	public static IntegerTypeParser typeParser() {
		return new IntegerTypeParser();
	}
	
	public static IntegerContentParserFactory contentParserFactory() {
		return new IntegerContentParserFactory();
	}
	
}

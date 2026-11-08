package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.schema.type.support.IntegerContentParserFactory;
import com.lmlasmo.gioscito.schema.type.support.IntegerTypeParser;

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

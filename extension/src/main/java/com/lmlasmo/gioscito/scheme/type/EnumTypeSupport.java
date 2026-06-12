package com.lmlasmo.gioscito.scheme.type;

import com.lmlasmo.gioscito.scheme.type.support.EnumContentParserFactory;
import com.lmlasmo.gioscito.scheme.type.support.EnumTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EnumTypeSupport {
	
	public static EnumTypeParser typeParser() {
		return new EnumTypeParser();
	}
	
	public static EnumContentParserFactory contentParserFactory() {
		return new EnumContentParserFactory();
	}
	
}

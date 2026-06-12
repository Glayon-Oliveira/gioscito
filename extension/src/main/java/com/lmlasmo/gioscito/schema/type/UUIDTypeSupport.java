package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.schema.type.support.UUIDContentParserFactory;
import com.lmlasmo.gioscito.schema.type.support.UUIDTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UUIDTypeSupport {
	
	public static UUIDTypeParser typeParser() {
		return new UUIDTypeParser();
	}
	
	public static UUIDContentParserFactory contentParserFactory() {
		return new UUIDContentParserFactory();
	}
	
}

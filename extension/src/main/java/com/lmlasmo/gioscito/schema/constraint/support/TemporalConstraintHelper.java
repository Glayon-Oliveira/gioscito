package com.lmlasmo.gioscito.schema.constraint.support;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.time.temporal.Temporal;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

public interface TemporalConstraintHelper {
	
	public static FieldConstraintParserResult<? extends FieldConstraint> parse(String value, String constraintName,
			Function<Temporal, ? extends FieldConstraint> func) {
		
		try {
			LocalDateTime datetime = LocalDateTime.parse(value);
		    return new FieldConstraintParserResult<>(func.apply(datetime));
		} catch (DateTimeParseException ignored) {
		    try {
		    	LocalDate date = LocalDate.parse(value);
		        return new FieldConstraintParserResult<>(func.apply(date));
		    } catch (DateTimeParseException e) {
		        return ResultErrorHelper.mountConstraintError(
		        		constraintName,
		        		"Expected a date or date time value in ISO format"
		        		);
		    }
		}
	}

	public static Instant normalizeToInstant(Temporal value) {
	    if (value == null) {
	        return LocalDateTime.now().toInstant(ZoneOffset.UTC);
	    }else if (value instanceof LocalDate date) {
	        return date.atStartOfDay(ZoneOffset.UTC).toInstant();
	    }else if (value instanceof LocalDateTime datetime) {
	        return datetime.toInstant(ZoneOffset.UTC);
	    }else if (value instanceof Instant timestamp) {
	        return timestamp;
	    }
	    
	    try {
	    	return Instant.from(value);
	    }catch(DateTimeException e) {
	    	throw new IllegalArgumentException("Unsupported temporal type");
	    }
	}
	
}

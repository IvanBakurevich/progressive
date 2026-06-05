package com.github.ivanbakurevich.progressive.core.config.jackson;


import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.exc.InvalidFormatException;

public class BooleanDeserializer extends ValueDeserializer<Boolean> {

    @Override
    public Boolean deserialize(JsonParser parser, DeserializationContext ctxt) throws JacksonException {
        String value = parser.getString();
        return switch (value) {
            case "true" -> Boolean.TRUE;
            case "false" -> Boolean.FALSE;
            default -> throw InvalidFormatException.from(
                    parser,
                    "Expected 'true' or 'false' but got '" + value + "'",
                    value,
                    Boolean.class
            );
        };
    }
}

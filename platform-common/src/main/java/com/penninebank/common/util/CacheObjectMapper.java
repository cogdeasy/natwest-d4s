package com.penninebank.common.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

/**
 * Object mapper configured for the distributed cache where heterogeneous value
 * objects are stored under a single namespace. Default typing is enabled so the
 * concrete type is preserved across serialization round-trips and callers get
 * back the exact object they cached.
 */
public final class CacheObjectMapper {

    private static final ObjectMapper MAPPER = build();

    private CacheObjectMapper() {
    }

    private static ObjectMapper build() {
        ObjectMapper mapper = new ObjectMapper();
        BasicPolymorphicTypeValidator validator = BasicPolymorphicTypeValidator.builder()
                .allowIfBaseType(Object.class)
                .build();
        mapper.activateDefaultTyping(validator, ObjectMapper.DefaultTyping.NON_FINAL);
        return mapper;
    }

    public static ObjectMapper get() {
        return MAPPER;
    }
}

package com.longcheng.langxi.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;
import java.util.StringJoiner;

@Component
public class QueryCacheKeyBuilder {

    private final ObjectMapper objectMapper;

    public QueryCacheKeyBuilder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String build(String className, String methodName, Object[] args) {
        StringJoiner joiner = new StringJoiner("|");
        joiner.add(className).add(methodName);
        if (args == null) {
            return joiner.toString();
        }
        for (Object arg : args) {
            if (arg instanceof HttpServletRequest) {
                HttpServletRequest request = (HttpServletRequest) arg;
                joiner.add(request.getRequestURI());
                joiner.add(String.valueOf(request.getQueryString()));
                String authorization = request.getHeader("Authorization");
                if (authorization != null && !authorization.trim().isEmpty()) {
                    joiner.add(authorization);
                }
                continue;
            }
            joiner.add(serializeArg(arg));
        }
        return joiner.toString();
    }

    private String serializeArg(Object arg) {
        if (arg == null) {
            return "null";
        }
        Class<?> type = arg.getClass();
        if (type.isPrimitive() || arg instanceof Number || arg instanceof CharSequence || arg instanceof Boolean || arg instanceof Enum) {
            return String.valueOf(arg);
        }
        if (type.isArray()) {
            StringJoiner joiner = new StringJoiner(",", "[", "]");
            int length = Array.getLength(arg);
            for (int i = 0; i < length; i++) {
                joiner.add(serializeArg(Array.get(arg, i)));
            }
            return joiner.toString();
        }
        if (arg instanceof Collection || arg instanceof Map) {
            try {
                return objectMapper.writeValueAsString(arg);
            } catch (JsonProcessingException e) {
                return String.valueOf(arg);
            }
        }
        try {
            return objectMapper.writeValueAsString(arg);
        } catch (JsonProcessingException e) {
            return String.valueOf(arg);
        }
    }
}

package net.enset.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonSerializer<T> {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String toJson(T object) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Impossible de serialiser l'objet en JSON", e);
        }
    }
}

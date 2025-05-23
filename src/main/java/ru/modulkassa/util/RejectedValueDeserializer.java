package ru.modulkassa.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import ru.modulkassa.dto.response.RejectedValue;

import java.io.IOException;

public class RejectedValueDeserializer extends JsonDeserializer<RejectedValue> {

    @Override
    public RejectedValue deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);

        if (node.isTextual() && node.asText().isEmpty()) {
            return null; // пустая строка — вернуть null
        }

        // преобразовать в RejectedValue если это объект
        return p.getCodec().treeToValue(node, RejectedValue.class);
    }
}
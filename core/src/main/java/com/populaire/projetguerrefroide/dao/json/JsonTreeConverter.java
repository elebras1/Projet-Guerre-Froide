package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.JsonReader;
import com.dslplatform.json.JsonWriter;
import com.dslplatform.json.ObjectConverter;

import java.io.IOException;
import java.io.UncheckedIOException;

public final class JsonTreeConverter {
    public static final JsonReader.ReadObject<Object> JSON_READER = ObjectConverter::deserializeObject;
    public static final JsonWriter.WriteObject<Object> JSON_WRITER = (writer, value) -> {
        try {
            ObjectConverter.serializeObject(value, writer);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    };

    private JsonTreeConverter() {
    }
}

package io.github.klaus10.jsonb;

import org.postgresql.util.PGobject;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

import java.sql.SQLException;

/**
 * Binds a {@link JsonbString} as a {@code jsonb} parameter.
 *
 * <p>The type name set on the {@link PGobject} is what tells the driver to send the value
 * with the {@code jsonb} OID rather than as text, which is the whole point: without it the
 * server sees {@code character varying} and refuses the assignment.
 */
@WritingConverter
public class JsonbStringWriteConverter implements Converter<JsonbString, PGobject> {

    @Override
    public PGobject convert(JsonbString source) {
        if (source == null || source.value() == null) {
            return null;
        }
        PGobject pgObject = new PGobject();
        pgObject.setType("jsonb");
        try {
            pgObject.setValue(source.value());
        } catch (SQLException e) {
            // PGobject.setValue declares SQLException but the base implementation never
            // throws it. Wrapping keeps the converter signature clean rather than
            // pushing a checked exception into every caller.
            throw new IllegalArgumentException("Could not bind value as jsonb", e);
        }
        return pgObject;
    }
}

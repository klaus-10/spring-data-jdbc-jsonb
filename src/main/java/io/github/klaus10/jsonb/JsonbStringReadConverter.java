package io.github.klaus10.jsonb;

import org.postgresql.util.PGobject;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

/**
 * Reads a {@code jsonb} column back into a {@link JsonbString}.
 *
 * <p>The driver hands every non-standard type back as a {@link PGobject}, so this
 * converter's source type is shared with {@code json}, {@code hstore}, enums and the
 * geometric types. Spring selects a reading converter by the pair of source and target
 * types, so this one is only consulted for fields declared {@code JsonbString} and does
 * not interfere with those. If you register a second {@code PGobject} reading converter
 * for the same target type, the later registration wins silently.
 */
@ReadingConverter
public class JsonbStringReadConverter implements Converter<PGobject, JsonbString> {

    @Override
    public JsonbString convert(PGobject source) {
        return source == null ? null : JsonbString.of(source.getValue());
    }
}

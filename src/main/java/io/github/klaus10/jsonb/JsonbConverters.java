package io.github.klaus10.jsonb;

import org.springframework.core.convert.converter.Converter;

import java.util.List;

/**
 * The converters this module contributes, for registration with Spring Data JDBC.
 *
 * <p>Both directions must be registered. Registering only the writing converter is the
 * common half-fix: inserts start working, and every read then fails with a conversion
 * error that names {@code PGobject}, which sends you looking at the wrong end.
 *
 * <pre>{@code
 * @Configuration
 * class JdbcConfig extends AbstractJdbcConfiguration {
 *
 *     @Override
 *     public JdbcCustomConversions jdbcCustomConversions() {
 *         return new JdbcCustomConversions(JsonbConverters.all());
 *     }
 * }
 * }</pre>
 *
 * <p>If you already have your own converters, concatenate rather than replace:
 * {@code Stream.concat(JsonbConverters.all().stream(), mine.stream()).toList()}.
 */
public final class JsonbConverters {

    private JsonbConverters() {
    }

    public static List<Converter<?, ?>> all() {
        return List.of(
                new JsonbStringWriteConverter(),
                new JsonbStringReadConverter());
    }
}

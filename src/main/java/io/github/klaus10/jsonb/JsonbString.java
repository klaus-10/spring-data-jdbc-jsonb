package io.github.klaus10.jsonb;

/**
 * A JSON document, carried as a string, that belongs in a PostgreSQL {@code jsonb} column.
 *
 * <p>Spring Data JDBC binds a {@code String} field as {@code varchar}. PostgreSQL will not
 * implicitly cast {@code varchar} to {@code jsonb}, so writing a {@code String} to a
 * {@code jsonb} column fails at the server with:
 *
 * <pre>
 * ERROR: column "data" is of type jsonb but expression is of type character varying
 * </pre>
 *
 * <p>Declaring the field as {@code JsonbString} instead gives the converters in this
 * package a distinct type to hang off, so the value is bound as a {@link
 * org.postgresql.util.PGobject} of type {@code jsonb} and the cast never arises.
 *
 * <pre>{@code
 * @Table("expert_notification")
 * class NotificationRow {
 *     @Id private UUID id;
 *     private JsonbString data;   // not String
 * }
 * }</pre>
 *
 * <p>The value is passed through to PostgreSQL untouched; this type does not parse or
 * validate it. Invalid JSON is rejected by the server, not here.
 *
 * @param value the raw JSON text, or {@code null}
 */
public record JsonbString(String value) {

    /**
     * Wraps a JSON string, propagating {@code null} rather than wrapping it.
     *
     * <p>Returning {@code null} for a {@code null} input keeps a nullable column nullable:
     * a {@code JsonbString} holding {@code null} would otherwise be written as the JSON
     * literal {@code null}, which is a value, not the absence of one.
     */
    public static JsonbString of(String value) {
        return value == null ? null : new JsonbString(value);
    }
}

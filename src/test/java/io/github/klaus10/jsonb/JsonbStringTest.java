package io.github.klaus10.jsonb;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.postgresql.util.PGobject;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JsonbString and its converters, without a database")
class JsonbStringTest {

    private final JsonbStringWriteConverter write = new JsonbStringWriteConverter();
    private final JsonbStringReadConverter read = new JsonbStringReadConverter();

    @Test
    @DisplayName("of(null) yields null, not a wrapper around null")
    void ofNullIsNull() {
        assertThat(JsonbString.of(null)).isNull();
    }

    @Test
    @DisplayName("the bound parameter declares the jsonb type")
    void writesTheJsonbTypeName() {
        PGobject bound = write.convert(JsonbString.of("{\"a\":1}"));

        assertThat(bound).isNotNull();
        // If this reads "json" or is left unset, PostgreSQL rejects the insert. It is the
        // single line the whole module turns on.
        assertThat(bound.getType()).isEqualTo("jsonb");
        assertThat(bound.getValue()).isEqualTo("{\"a\":1}");
    }

    @Test
    @DisplayName("the value is passed through unparsed")
    void doesNotReformatTheJson() {
        String ugly = "{  \"a\" :   1 }";

        assertThat(write.convert(JsonbString.of(ugly)).getValue()).isEqualTo(ugly);
    }

    @Test
    @DisplayName("a null PGobject reads back as null")
    void readsNullSafely() {
        assertThat(read.convert(null)).isNull();

        PGobject empty = new PGobject();
        empty.setType("jsonb");
        assertThat(read.convert(empty)).isNull();
    }
}

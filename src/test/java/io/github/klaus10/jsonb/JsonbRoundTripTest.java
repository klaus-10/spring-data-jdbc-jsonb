package io.github.klaus10.jsonb;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Proves the value reaches PostgreSQL as {@code jsonb} rather than as text.
 *
 * <p>A test that only asserts the string comes back unchanged passes just as well when
 * the column is {@code text}, so it would not have caught the bug this module exists for.
 * The assertion that matters is {@code data ->> 'key'}: the {@code ->>} operator does not
 * exist for {@code varchar}, so it can only succeed if the server really stored JSON.
 */
@DisplayName("jsonb round trip against a real PostgreSQL")
class JsonbRoundTripTest {

    private static PostgreSQLContainer<?> postgres;
    private static DataSource dataSource;
    private JdbcTemplate jdbc;

    @BeforeAll
    static void startDatabase() {
        postgres = new PostgreSQLContainer<>("postgres:16-alpine");
        postgres.start();

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(postgres.getJdbcUrl());
        config.setUsername(postgres.getUsername());
        config.setPassword(postgres.getPassword());
        dataSource = new HikariDataSource(config);
    }

    @AfterAll
    static void stopDatabase() {
        if (dataSource instanceof HikariDataSource hikari) {
            hikari.close();
        }
        if (postgres != null) {
            postgres.stop();
        }
    }

    @BeforeEach
    void createTable() {
        jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("DROP TABLE IF EXISTS document");
        jdbc.execute("CREATE TABLE document (id serial PRIMARY KEY, payload jsonb)");
    }

    private final JsonbStringWriteConverter write = new JsonbStringWriteConverter();
    private final JsonbStringReadConverter read = new JsonbStringReadConverter();

    @Test
    @DisplayName("a JsonbString inserts into a jsonb column")
    void insertsIntoJsonbColumn() {
        jdbc.update("INSERT INTO document (payload) VALUES (?)",
                write.convert(JsonbString.of("{\"consumerId\":\"abc\",\"count\":3}")));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM document", Integer.class)).isEqualTo(1);
    }

    @Test
    @DisplayName("the stored value is queryable as JSON, not as text")
    void storesRealJsonNotAQuotedString() {
        jdbc.update("INSERT INTO document (payload) VALUES (?)",
                write.convert(JsonbString.of("{\"consumerId\":\"abc\",\"count\":3}")));

        // ->> is a jsonb operator. Reaching a value through it is the proof.
        assertThat(jdbc.queryForObject("SELECT payload ->> 'consumerId' FROM document", String.class))
                .isEqualTo("abc");
        assertThat(jdbc.queryForObject("SELECT payload -> 'count' FROM document", String.class))
                .isEqualTo("3");
    }

    @Test
    @DisplayName("a plain String is rejected by the server")
    void plainStringFails() {
        // The failure this module removes. Kept as a test so the module's reason to
        // exist is executable rather than described in a README.
        assertThatThrownBy(() ->
                jdbc.update("INSERT INTO document (payload) VALUES (?)", "{\"a\":1}"))
                // Spring's translated message names only the statement, so the assertion
                // has to reach the driver's own exception to see what the server said.
                .rootCause()
                .hasMessageContaining("is of type jsonb")
                .hasMessageContaining("character varying");
    }

    @Test
    @DisplayName("what was written reads back through the read converter")
    void readsBackThroughTheConverter() {
        String json = "{\"nested\":{\"ok\":true},\"list\":[1,2,3]}";
        jdbc.update("INSERT INTO document (payload) VALUES (?)", write.convert(JsonbString.of(json)));

        Object raw = jdbc.queryForObject("SELECT payload FROM document", Object.class);
        JsonbString result = (JsonbString) new DefaultConversionService() {{
            addConverter(read);
        }}.convert(raw, JsonbString.class);

        assertThat(result).isNotNull();
        assertThat(result.value()).contains("\"ok\": true");
    }

    @Test
    @DisplayName("null stays null rather than becoming the JSON literal null")
    void nullIsNotWrittenAsJsonNull() {
        jdbc.update("INSERT INTO document (payload) VALUES (?)", write.convert(JsonbString.of(null)));

        assertThat(jdbc.queryForObject("SELECT payload IS NULL FROM document", Boolean.class)).isTrue();
        // The distinction is real in jsonb: 'null'::jsonb is a value and IS NULL is false
        // for it, so a wrapper that survived a null input would change query results.
        assertThat(jdbc.queryForObject("SELECT 'null'::jsonb IS NULL", Boolean.class)).isFalse();
    }
}

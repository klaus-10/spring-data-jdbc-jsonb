# spring-data-jdbc-jsonb

PostgreSQL `jsonb` columns for Spring Data JDBC.

If you have hit this, this is the fix:

```
ERROR: column "data" is of type jsonb but expression is of type character varying
```

Java 21 · Spring Data JDBC 3.4 · PostgreSQL driver 42.7 · Apache-2.0

## The problem

Spring Data JDBC binds a `String` field as `varchar`, and PostgreSQL will not implicitly
cast `varchar` to `jsonb`. So an entity with a `String` field against a `jsonb` column
fails at the server on every insert — and if the mapping is only used by a background job,
it can fail for a long time before anyone notices.

## Usage

Declare the field as `JsonbString` rather than `String`:

```java
@Table("notification")
class NotificationRow {
    @Id private UUID id;
    private JsonbString data;
}

row.setData(JsonbString.of(objectMapper.writeValueAsString(payload)));
```

Register both converters:

```java
@Configuration
class JdbcConfig extends AbstractJdbcConfiguration {
    @Override
    public JdbcCustomConversions jdbcCustomConversions() {
        return new JdbcCustomConversions(JsonbConverters.all());
    }
}
```

Already have your own converters? Concatenate rather than replace:

```java
new JdbcCustomConversions(
        Stream.concat(JsonbConverters.all().stream(), mine.stream()).toList());
```

**Both directions must be registered.** Registering only the writing converter is the
common half-fix: inserts start working, and every read then fails with a conversion error
naming `PGobject`, which sends you looking at the wrong end of the problem.

## What it does not do

It does not parse, validate or reformat the JSON — the value is passed to PostgreSQL
untouched, and invalid JSON is rejected by the server rather than here. It does not
serialise objects for you; bring your own `ObjectMapper`. It has no opinion about which
column is `json` and which is `jsonb`, beyond binding as `jsonb`.

`JsonbString.of(null)` returns `null` rather than a wrapper around `null`. That keeps a
nullable column nullable: `'null'::jsonb` is a value, and `IS NULL` is false for it, so a
wrapper that survived a null input would quietly change query results.

## Tests

The round-trip tests run against a real PostgreSQL through Testcontainers and assert
`payload ->> 'key'`, not that the string survives unchanged. `->>` does not exist for
`varchar`, so it can only pass if the server really stored JSON — a string comparison
passes just as well when the column is `text`, which is why it would not have caught the
bug this library exists for.

```bash
./gradlew build     # needs a running Docker daemon
```

## Installing

Not on Maven Central yet.

```bash
./gradlew publishToMavenLocal
```

```kotlin
dependencies {
    implementation("io.github.klaus10:spring-data-jdbc-jsonb:0.1.0")
}
```

If Maven Central publication would be useful to you, say so in an issue — it is a
packaging decision, not a technical one, and it is easier to justify with a request
behind it.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). A bug report naming a column type this gets wrong
is as useful as a patch.

## Licence

Apache-2.0. See [LICENSE](LICENSE).

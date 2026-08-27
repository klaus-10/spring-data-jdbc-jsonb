# Contributing

Small, focused changes are the easiest to accept. A bug report naming a case this gets
wrong is worth as much as a patch.

## Getting a build

```bash
./gradlew build
```

Java 21 is required; the Gradle toolchain will fetch one if your default JDK is older.
The tests start a PostgreSQL container through Testcontainers, so a running Docker daemon
is needed.

## What a good change looks like

**Every behavioural change comes with a test that fails without it.** Not as a formality:
a test that only asserts the string survives a round trip passes when the column is
`text`, so it proves nothing about jsonb binding. Assert through a jsonb operator such as
`->>`.

If you are unsure whether a test really covers the case, reintroduce the bug locally and
check that it goes red.

**Comments explain why, not what.** The existing ones record the failure that motivated a
line. Match that; a comment restating the code is noise.

## Scope

In scope: correctness, support for other PostgreSQL types that need the same treatment, better
failure messages.

Out of scope: JSON serialisation (bring your own `ObjectMapper`), an ORM abstraction, a Spring Boot
auto-configuration module before the API has settled.

## Security

Do not open a public issue for a vulnerability. See [SECURITY.md](SECURITY.md).

## Licence

Contributions are accepted under Apache-2.0, the licence of this repository.

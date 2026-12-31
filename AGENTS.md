# AGENTS.md

Instructions for AI coding agents working on this repository.

## Language

Use **English** for everything written in this repository and on its GitHub project:

- source code: identifiers, log messages, exception messages, string constants
- comments and Javadoc
- documentation (README, Markdown files)
- commit messages
- issues, pull request titles and descriptions, review comments and replies

This applies even when the request you receive is written in another language.

## Project

A Java library built with Maven, published on Maven Central as `io.github.enr`.

- Java 25 (`maven.compiler.release` in `pom.xml`).
- Always use the Maven wrapper (`./mvnw`), never a system `mvn`.
- Dependencies from JitPack (`com.github.enr`) are resolved through `.mvn/settings.xml`:
  pass `-s .mvn/settings.xml`, or use the `.sdlc` scripts that already do it.

## Common tasks

Use the scripts in `.sdlc/`, which are the same in all these libraries:

| Script | Purpose |
| --- | --- |
| `.sdlc/fmt` | Format Java sources and POM files, sort imports |
| `.sdlc/ci` | Full CI build: format check, tests, JaCoCo coverage, PIT mutation testing |
| `.sdlc/deps-available-updates` | List available dependency and plugin updates |
| `.sdlc/deps-update` | Update the versions declared in `pom.xml` |
| `.sdlc/release` | Release a version (maintainers only) |
| `.sdlc/publish` | Publish a released version to Maven Central (maintainers only, needs the GPG key) |

Before proposing a change, run `.sdlc/fmt` and then `.sdlc/ci`: both must succeed.

## Conventions

- Keep `pom.xml` aligned with the other libraries: dependency and plugin versions go in
  `<artifactId>.version` properties, coverage thresholds in `coverage.*` properties.
- Do not lower coverage thresholds or skip, disable or delete tests to get a green build.
- Add or update tests for every behaviour change.
- Keep commit messages short and imperative (for example `Add timeout to UrlResource`),
  with a body explaining why when the change is not obvious.

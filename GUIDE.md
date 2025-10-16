# Application Monitor — Guide

This document describes how to build, run, configure, and test the Application Monitor project located at the project root.

## Project overview

- Project artifact: `Application_Monitor` (groupId `com.krk.am`).
- Purpose: a small Spring Boot application that exposes application metadata and uses Spring Boot Actuator and Micrometer Prometheus registry to support monitoring.
- Main class: `com.krk.am.ApplicationMonitorApplication`.
- Controller exposing info: `com.krk.am.controller.MainController` which serves `/v1/info`.

## Prerequisites

- Java 17 (the project `pom.xml` sets `<java.version>17</java.version>`).
- Apache Maven (3.6+ recommended).
- (Optional) Docker if you want to build container images.

Verify Java and Maven on Linux/Bash:

```bash
java -version
mvn -version
```

## Build

From the project root (where `pom.xml` is located) run:

```bash
mvn -U -DskipTests package
```

- This will produce a runnable jar under `target/` (the project currently includes `Application_Monitor-1.jar.original` in the `target/` directory during the example run).

## Run

Run the application with the packaged jar or through Maven.

Run the jar directly:

```bash
java -jar target/Application_Monitor-1.jar
```

Or run with Maven (works in development):

```bash
mvn spring-boot:run
```

By default the application will start on port 8080 (Spring Boot default) unless overridden by configuration or environment variables.

## Configuration

Key configuration is in `src/main/resources/application.properties`:

- `spring.application.name` — application name (default `Application_Monitor`).
- `info.spring.application.version` — expanded from the Maven project version during build.
- `management.endpoints.web.exposure.include=*` — exposes actuator endpoints over HTTP.
- `management.endpoint.health.show-details=always` — show health details.

You can override settings using environment variables or command-line `-D` properties. Example to change server port:

```bash
java -jar target/Application_Monitor-1.jar --server.port=9090
```

Or via environment variable (bash):

```bash
export SERVER_PORT=9090
java -jar target/Application_Monitor-1.jar
```

## Endpoints

The project exposes:

- GET /v1/info — returns JSON with application metadata (name, version, start date, author, Java version). This is implemented by `MainController`.
- Actuator endpoints (because `management.endpoints.web.exposure.include=*`) such as `/actuator/health`, `/actuator/info`, `/actuator/metrics`, `/actuator/prometheus` (micrometer Prometheus registry is on the classpath and available at `/actuator/prometheus` when enabled).

Example using curl:

```bash
curl -s http://localhost:8080/v1/info | jq
curl -s http://localhost:8080/actuator/health | jq
curl -s http://localhost:8080/actuator/prometheus | head -n 40
```

If `jq` is unavailable, the raw JSON will still be printed.

## Tests

There is a test class in the repository (typical Spring Boot test). Run tests with:

```bash
mvn test
```

If you want to skip tests while packaging, use `-DskipTests` as shown in the Build section.

## Troubleshooting

- If the application fails to start: check the logs printed to stdout/stderr for stack traces. Common issues are Java version mismatches.
- If `/v1/info` fails: ensure the application started successfully and that `BuildProperties` are available — the `spring-boot-maven-plugin` generates build-info at build time (the plugin is configured in `pom.xml`). If `build-info` was not generated, the application may fail at autowire time; build with the Spring Boot Maven plugin to ensure `build-info` is created.
- If actuator endpoints are not visible: ensure `management.endpoints.web.exposure.include=*` is present (it is by default in `application.properties`), and that network/firewall allows the chosen port.

## Notes and next steps

- The project includes Micrometer's Prometheus registry — connect Prometheus to scrape `/actuator/prometheus` if you want time-series metrics.
- Consider adding authentication to actuator endpoints before exposing to untrusted networks.

## Files of interest

- `pom.xml` — build configuration and dependencies.
- `src/main/java/com/krk/am/ApplicationMonitorApplication.java` — Spring Boot main.
- `src/main/java/com/krk/am/controller/MainController.java` — `/v1/info` endpoint.
- `src/main/resources/application.properties` — runtime configuration.

If you'd like, I can also update `HELP.md` with a short pointer to `GUIDE.md` or create a `README.md` with similar content. Which would you prefer?

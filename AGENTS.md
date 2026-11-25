# Repository Guidelines

## Proyecto principal y orden de referencia

La carpeta principal es **`C:/SCM_TRABAJOS/impresora3d_java1`**. Implementa los cambios y ejecuta la compilación, las pruebas y el arranque en esa carpeta. Su código y configuración tienen prioridad.

Cuando necesites orientación, consulta estas referencias en orden de prioridad. Pasa a la siguiente si la anterior no está disponible o no resuelve la duda.

1. `impresora3d_java`
2. `IMPRESORA 3D_docs`
3. `C:/SCM_TRABAJOS/Impresora3D_java_sprinbot`
4. `C:/SCM_TRABAJOS/microservices_ejemplo_olarte`

Usa estas referencias solo como guía de consulta y adapta los patrones pertinentes al proyecto principal.

## Tecnologías y acceso a datos

El proyecto principal es una aplicación **Java 21 con Spring Boot**, compilada con **Maven**. Los CRUD de usuarios y roles usan **MySQL** mediante **Spring JDBC** y MySQL Connector/J. Configura la conexión con `DB_URL`, `DB_USER` y `DB_PASSWORD`.

## Project Structure and Module Organization

Production code lives under `src/main/java/com/proyecto/impresora3d`. The `controller` package defines HTTP endpoints, `services` contains validation logic, `repository` contains JDBC queries, and `entity` holds domain classes such as `Usuario`, `Roles`, and `Permisos`. Application settings live in `src/main/resources/application.properties`. Tests belong under `src/test/java`, mirroring the production packages. Maven writes generated output to `target/`.

## Build, Test, and Development Commands

Run these commands from the project root with JDK 21. On macOS or Linux, use `./mvnw` in place of `./mvnw.cmd`.

- `./mvnw.cmd clean verify` clears previous output, builds the application, and runs Maven checks.
- `./mvnw.cmd test` runs the test suite.
- `./mvnw.cmd spring-boot:run` starts the local application. Use `GET /usuarios` or `GET /roles` to check the connection to MySQL.

Keep local credentials out of committed properties files.

## Coding Style and Naming Conventions

Use four spaces for indentation in new Java code and preserve the surrounding style in existing files. Use lowercase package names, PascalCase classes, and lower camel case for new methods and fields. Follow the existing Spanish domain vocabulary, such as `consultarUsuarios`, and preserve API field names when refactoring. The Maven build configures no formatter or linter.

## Testing Guidelines

Use JUnit Jupiter and Spring Boot test support. Name test classes `<ClassName>Test` or `<ClassName>Tests`. The existing `Impresora3dApplicationTests` checks that the Spring context starts. Add focused assertions for changed validation rules or endpoint responses. The build enforces no coverage threshold.

## Commit and Pull Request Guidelines

Use short, imperative commit subjects such as `Validate user email`. Keep each pull request focused, describe the behavior change and how you verified it, and link the relevant issue when available. For API changes, include a sample request and response.

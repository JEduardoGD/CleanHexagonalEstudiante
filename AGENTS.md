# OrderFlow

## Build and test

- Run Maven from the root with JDK 25. There is no Maven wrapper; the Dockerfile uses Maven 3.9.11.
- To test the application and domain without starting Spring Boot: `mvn -pl application -am test`. To run one application test class: `mvn -pl application -am "-Dtest=PayOrderServiceTest" "-Dsurefire.failIfNoSpecifiedTests=false" test`. The second flag lets upstream modules run without a matching class.
- `mvn verify` adds JaCoCo coverage checks (70% instruction coverage per bundle) and generates the aggregate report at `report/target/site/jacoco-aggregate/index.html`.
- `UseCaseIntegrationWithContainersTest` starts PostgreSQL 16 via Testcontainers and needs Docker. `UseCaseIntegrationTest` and `OrderFlowE2ETest` use the configured datasource; the test-scope H2 dependency does not override the PostgreSQL URL. The E2E test imports `TestSecurityConfig`.

## Wiring and local runtime

- `boot` is the runnable module: `com.mfpe.OrderFlowApplication` scans `com.mfpe`, and `boot`'s `UseCaseConfig` wires application services to adapters. Keep order rules in `domain`, use cases and ports in `application`, and REST/security, JPA, and external-service adapters in `infraestructure` (the spelling is part of the Maven module path).
- Package from the root with `mvn -pl boot -am package "-DskipTests"` and run `java -jar boot/target/boot-1.0-SNAPSHOT.jar`.
- `docker compose up -d keycloak` imports `orderflow-realm` and exposes Keycloak on port 8180; Compose does not supply PostgreSQL. Runtime defaults to `localhost:5432/orderflowdb`; override with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `KEYCLOAK_ISSUER_URI` as needed. Set `JPA_DDL_AUTO` before pointing at a database you want to keep: the default is `create-drop`.

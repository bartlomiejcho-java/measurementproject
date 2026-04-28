package pl.app.measurement.support;

import org.testcontainers.containers.PostgreSQLContainer;

public final class PostgresContainer {

    public static final PostgreSQLContainer<?> INSTANCE =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("airquality")
                    .withUsername("airquality")
                    .withPassword("airquality")
                    .withReuse(true);

    static { INSTANCE.start(); }

    private PostgresContainer() {}
}

package com.prodops.sentinel;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.sql.DriverManager;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.*;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers(disabledWithoutDocker = true)
class PgVectorContainerTest {
    @Container
    static final PostgreSQLContainer db = new PostgreSQLContainer(
            DockerImageName.parse("pgvector/pgvector:pg17").asCompatibleSubstituteFor("postgres"));

    @Test void vectorExtensionWorks() throws Exception {
        try (var c = DriverManager.getConnection(db.getJdbcUrl(), db.getUsername(), db.getPassword());
                var s = c.createStatement()) {
            s.execute("CREATE EXTENSION IF NOT EXISTS vector");
            var r = s.executeQuery("SELECT '[1,0]'::vector <=> '[1,0]'::vector = 0");
            assertTrue(r.next() && r.getBoolean(1));
        }
    }
}

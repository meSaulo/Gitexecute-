package com.gitexecute.gitexecute;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Sobe o Spring inteiro com um Postgres de verdade, então só roda quando você pede:
 *   createdb gitexecute_test && RUN_DB_TESTS=true ./mvnw test
 * Sem isso o teste é ignorado e `./mvnw test` passa sem precisar de banco.
 */
@SpringBootTest
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
class GitexecuteApplicationTests {

    @Test
    void contextLoads() {
    }
}

package io.github.rawdath28.minijira;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/** Vérifie que l'application démarre (configuration, migrations Flyway, validation JPA). */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MiniJiraApplicationTests {

	@Test
	void contextLoads() {
	}

}

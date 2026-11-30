package io.github.bubalehich.security.user;

import io.github.bubalehich.security.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class PasswordStorageTest {

	@Autowired
	private JdbcClient jdbcClient;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void storesSaltedHashInsteadOfPlainPassword() {
		String stored = jdbcClient.sql("SELECT password FROM users WHERE email = ?")
				.param("user@example.com")
				.query(String.class)
				.single();

		assertThat(stored).isNotEqualTo("password").startsWith("{bcrypt}$2a$10$");
		assertThat(passwordEncoder.matches("password", stored)).isTrue();
	}

	@Test
	void samePasswordGetsDifferentHashesBecauseOfRandomSalt() {
		String first = passwordEncoder.encode("password");
		String second = passwordEncoder.encode("password");

		assertThat(first).isNotEqualTo(second);
		assertThat(passwordEncoder.matches("password", first)).isTrue();
		assertThat(passwordEncoder.matches("password", second)).isTrue();
	}

}

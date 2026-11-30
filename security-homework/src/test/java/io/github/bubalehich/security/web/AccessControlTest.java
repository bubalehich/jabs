package io.github.bubalehich.security.web;

import io.github.bubalehich.security.TestcontainersConfiguration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AccessControlTest {

	@Autowired
	private MockMvcTester mvc;

	@ParameterizedTest(name = "{0} GET {1} -> {2}")
	@CsvSource({
			"info@example.com,  /info,                 200",
			"info@example.com,  /admin,                403",
			"info@example.com,  /admin/blocked-users,  403",
			"admin@example.com, /info,                 403",
			"admin@example.com, /admin,                200",
			"admin@example.com, /admin/blocked-users,  200",
			"super@example.com, /info,                 200",
			"super@example.com, /admin,                200",
			"super@example.com, /admin/blocked-users,  200",
			"user@example.com,  /info,                 403",
			"user@example.com,  /admin,                403",
			"user@example.com,  /about,                200"
	})
	void appliesPermissions(String email, String path, int status) {
		assertThat(mvc.get().uri(path).with(httpBasic(email, "password")))
				.hasStatus(status);
	}

}

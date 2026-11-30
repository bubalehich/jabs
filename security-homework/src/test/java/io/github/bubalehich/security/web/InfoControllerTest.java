package io.github.bubalehich.security.web;

import io.github.bubalehich.security.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class InfoControllerTest {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void returnsStatsForAuthenticatedUser() {
		assertThat(mvc.get().uri("/info").with(httpBasic("user@example.com", "password")))
				.hasStatusOk()
				.bodyJson()
				.hasPathSatisfying("$.application", value -> value.assertThat().isEqualTo("MVC application"))
				.hasPathSatisfying("$.activeUsers", value -> value.assertThat().isNotNull())
				.hasPathSatisfying("$.requestsToday", value -> value.assertThat().isNotNull());
	}

	@Test
	void rejectsWrongPassword() {
		assertThat(mvc.get().uri("/info").with(httpBasic("user@example.com", "wrong")))
				.hasStatus(401);
	}

	@Test
	void rejectsAnonymousApiCall() {
		assertThat(mvc.get().uri("/info").accept(MediaType.APPLICATION_JSON))
				.hasStatus(401);
	}

	@Test
	void redirectsAnonymousBrowserToLoginPage() {
		assertThat(mvc.get().uri("/info").accept(MediaType.TEXT_HTML))
				.hasStatus3xxRedirection()
				.redirectedUrl()
				.endsWith("/login");
	}

}

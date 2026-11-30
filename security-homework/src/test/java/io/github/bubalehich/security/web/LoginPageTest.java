package io.github.bubalehich.security.web;

import io.github.bubalehich.security.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@DirtiesContext
class LoginPageTest {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void rendersCustomLoginPage() {
		assertThat(mvc.get().uri("/login"))
				.hasStatusOk()
				.bodyText()
				.contains("name=\"email\"", "name=\"password\"", "name=\"_csrf\"");
	}

	@ParameterizedTest
	@CsvSource({
			"error,   Wrong email or password.",
			"blocked, This email is blocked for 5 minutes.",
			"logout,  You have been signed out."
	})
	void showsLoginMessage(String parameter, String message) {
		assertThat(mvc.get().uri("/login?" + parameter))
				.hasStatusOk()
				.bodyText()
				.contains(message);
	}

	@Test
	void showsPermissionsOnHomePage() {
		assertThat(mvc.get().uri("/").with(httpBasic("super@example.com", "password")))
				.hasStatusOk()
				.bodyText()
				.contains("VIEW_INFO, VIEW_ADMIN")
				.doesNotContain("FACTOR_");
	}

	@Test
	void signsInWithEmailAndPassword() {
		assertThat(mvc.perform(formLogin("/login").userParameter("email").user("info@example.com").password("password")))
				.hasRedirectedUrl("/");
	}

	@Test
	void redirectsToErrorOnWrongPassword() {
		assertThat(mvc.perform(formLogin("/login").userParameter("email").user("admin@example.com").password("wrong")))
				.hasRedirectedUrl("/login?error");
	}

	@Test
	void rendersCustomLogoutPageAndSignsOut() {
		assertThat(mvc.get().uri("/logout").with(user("info@example.com")))
				.hasStatusOk()
				.bodyText()
				.contains("action=\"/logout\"", "name=\"_csrf\"");
		assertThat(mvc.perform(logout()))
				.hasRedirectedUrl("/login?logout");
	}

	@Test
	void blocksEmailAfterThreeFailedLogins() {
		for (int attempt = 0; attempt < 3; attempt++) {
			assertThat(mvc.perform(formLogin("/login").userParameter("email").user("user@example.com").password("wrong")))
					.hasRedirectedUrl("/login?error");
		}

		assertThat(mvc.perform(formLogin("/login").userParameter("email").user("user@example.com").password("password")))
				.hasRedirectedUrl("/login?blocked");
		assertThat(mvc.get().uri("/admin/blocked-users").with(httpBasic("admin@example.com", "password")))
				.hasStatusOk()
				.bodyJson()
				.hasPathSatisfying("$[*].email", emails -> emails.assertThat().asArray().contains("user@example.com"));
	}

}

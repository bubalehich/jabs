package io.github.bubalehich.security.web;

import io.github.bubalehich.security.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AboutControllerTest {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void isAvailableWithoutAuthentication() {
		assertThat(mvc.get().uri("/about"))
				.hasStatusOk()
				.bodyJson()
				.hasPathSatisfying("$.application", value -> value.assertThat().isEqualTo("security-app"));
	}

}

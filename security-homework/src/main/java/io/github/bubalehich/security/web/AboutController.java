package io.github.bubalehich.security.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AboutController {

	@GetMapping("/about")
	About about() {
		return new About("security-app", "Spring Security homework application");
	}

	record About(String application, String description) {
	}

}

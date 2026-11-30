package io.github.bubalehich.security.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@RestController
class InfoController {

	@GetMapping("/info")
	Info info() {
		ThreadLocalRandom random = ThreadLocalRandom.current();
		return new Info("MVC application", random.nextInt(1, 100), random.nextInt(100, 10_000), Instant.now());
	}

	record Info(String application, int activeUsers, int requestsToday, Instant generatedAt) {
	}

}

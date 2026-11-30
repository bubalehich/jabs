package io.github.bubalehich.security.login;

import io.github.bubalehich.security.login.LoginAttemptService.BlockedUser;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptServiceTest {

	private static final Instant START = Instant.parse("2026-12-01T10:00:00Z");

	private final MutableClock clock = new MutableClock(START);

	private final LoginAttemptService service = new LoginAttemptService(clock);

	@Test
	void doesNotBlockBeforeThirdFailure() {
		service.loginFailed("user@example.com");
		service.loginFailed("user@example.com");

		assertThat(service.isBlocked("user@example.com")).isFalse();
	}

	@Test
	void blocksEmailForFiveMinutesAfterThirdFailure() {
		failThreeTimes("user@example.com");

		assertThat(service.isBlocked("user@example.com")).isTrue();
		assertThat(service.blockedUsers())
				.containsExactly(new BlockedUser("user@example.com", START.plus(Duration.ofMinutes(5))));

		clock.advance(Duration.ofMinutes(5).minusSeconds(1));
		assertThat(service.isBlocked("user@example.com")).isTrue();

		clock.advance(Duration.ofSeconds(1));
		assertThat(service.isBlocked("user@example.com")).isFalse();
		assertThat(service.blockedUsers()).isEmpty();
	}

	@Test
	void treatsEmailCaseInsensitively() {
		service.loginFailed("User@Example.com");
		service.loginFailed("USER@EXAMPLE.COM");
		service.loginFailed("user@example.com");

		assertThat(service.isBlocked("uSeR@example.com")).isTrue();
	}

	@Test
	void forgetsOldFailures() {
		service.loginFailed("user@example.com");
		service.loginFailed("user@example.com");
		clock.advance(Duration.ofMinutes(5));
		service.loginFailed("user@example.com");

		assertThat(service.isBlocked("user@example.com")).isFalse();
	}

	@Test
	void doesNotAffectOtherEmails() {
		failThreeTimes("user@example.com");

		assertThat(service.isBlocked("info@example.com")).isFalse();
	}

	private void failThreeTimes(String email) {
		for (int attempt = 0; attempt < 3; attempt++) {
			service.loginFailed(email);
		}
	}

	private static final class MutableClock extends Clock {

		private Instant now;

		private MutableClock(Instant now) {
			this.now = now;
		}

		void advance(Duration duration) {
			now = now.plus(duration);
		}

		@Override
		public Instant instant() {
			return now;
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

	}

}

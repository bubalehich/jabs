package io.github.bubalehich.security.login;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class LoginAttemptService {

	static final int MAX_FAILED_ATTEMPTS = 3;

	static final Duration BLOCK_DURATION = Duration.ofMinutes(5);

	private final ConcurrentMap<String, Attempts> attempts = new ConcurrentHashMap<>();

	private final Clock clock;

	LoginAttemptService(Clock clock) {
		this.clock = clock;
	}

	public boolean isBlocked(String email) {
		Attempts current = attempts.get(normalize(email));
		return current != null && current.isBlocked(clock.instant());
	}

	public List<BlockedUser> blockedUsers() {
		Instant now = clock.instant();
		return attempts.entrySet().stream()
				.filter(entry -> entry.getValue().isBlocked(now))
				.map(entry -> new BlockedUser(entry.getKey(), entry.getValue().blockedUntil()))
				.sorted(Comparator.comparing(BlockedUser::email))
				.toList();
	}

	@EventListener
	void onFailure(AuthenticationFailureBadCredentialsEvent event) {
		loginFailed(event.getAuthentication().getName());
	}

	@EventListener
	void onSuccess(AuthenticationSuccessEvent event) {
		attempts.remove(normalize(event.getAuthentication().getName()));
	}

	void loginFailed(String email) {
		Instant now = clock.instant();
		attempts.values().removeIf(current -> current.isExpired(now));
		attempts.compute(normalize(email), (key, current) -> {
			int failures = current == null ? 1 : current.failures() + 1;
			Instant blockedUntil = failures >= MAX_FAILED_ATTEMPTS ? now.plus(BLOCK_DURATION) : null;
			return new Attempts(failures, now, blockedUntil);
		});
	}

	private static String normalize(String email) {
		return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
	}

	public record BlockedUser(String email, Instant blockedUntil) {
	}

	private record Attempts(int failures, Instant lastFailure, Instant blockedUntil) {

		boolean isBlocked(Instant now) {
			return blockedUntil != null && now.isBefore(blockedUntil);
		}

		boolean isExpired(Instant now) {
			Instant expiresAt = blockedUntil != null ? blockedUntil : lastFailure.plus(BLOCK_DURATION);
			return !now.isBefore(expiresAt);
		}

	}

}

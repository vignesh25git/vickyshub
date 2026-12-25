package com.vickyshub.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LoginAttemptService {

	private final int maxAttempts;
	private final Duration lockFor;
	private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

	public LoginAttemptService(
			@Value("${vickyshub.login.max-attempts:5}") int maxAttempts,
			@Value("${vickyshub.login.lock-minutes:15}") int lockMinutes) {
		this.maxAttempts = maxAttempts;
		this.lockFor = Duration.ofMinutes(lockMinutes);
	}

	public boolean blocked(String username) {
		Attempt attempt = attempts.get(key(username));
		if (attempt == null) {
			return false;
		}
		if (attempt.lockedUntil != null && Instant.now().isBefore(attempt.lockedUntil)) {
			return true;
		}
		if (attempt.lockedUntil != null && Instant.now().isAfter(attempt.lockedUntil)) {
			attempts.remove(key(username));
		}
		return false;
	}

	public void failed(String username) {
		attempts.compute(key(username), (ignored, current) -> {
			Attempt next = current == null ? new Attempt() : current;
			next.count++;
			if (next.count >= maxAttempts) {
				next.lockedUntil = Instant.now().plus(lockFor);
			}
			return next;
		});
	}

	public void succeeded(String username) {
		attempts.remove(key(username));
	}

	private static String key(String username) {
		return username == null ? "" : username.trim().toLowerCase();
	}

	private static final class Attempt {
		private int count;
		private Instant lockedUntil;
	}
}

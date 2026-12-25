package com.vickyshub.service;

import java.time.Instant;
import java.util.function.Function;
import java.util.function.Supplier;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;

@Service
public class JsonDocumentService {

	private final UserService users;

	public JsonDocumentService(UserService users) {
		this.users = users;
	}

	public Long currentUserId(String username) {
		return users.requireByUsername(username).getId();
	}

	public <T> String load(String username, JpaRepository<T, Long> repository, Function<T, String> payload) {
		Long userId = currentUserId(username);
		return repository.findById(userId).map(payload).orElse("{}");
	}

	@Transactional
	public <T> String save(
			String username,
			String body,
			String label,
			JpaRepository<T, Long> repository,
			Supplier<T> factory,
			java.util.function.BiConsumer<T, Long> setUserId,
			java.util.function.BiConsumer<T, String> setPayload,
			java.util.function.BiConsumer<T, Instant> setUpdatedAt) {
		if (body == null || !body.trim().startsWith("{")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, label + " data must be a JSON object");
		}
		Long userId = currentUserId(username);
		T state = repository.findById(userId).orElseGet(factory);
		setUserId.accept(state, userId);
		setPayload.accept(state, body);
		setUpdatedAt.accept(state, Instant.now());
		repository.save(state);
		return body;
	}
}

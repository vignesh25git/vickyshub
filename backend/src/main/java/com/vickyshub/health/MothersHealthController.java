package com.vickyshub.health;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.common.ApiException;
import com.vickyshub.user.UserService;

@RestController
@RequestMapping("/api/mothers-health")
public class MothersHealthController {

	private final HealthStateRepository states;
	private final UserService users;

	public MothersHealthController(HealthStateRepository states, UserService users) {
		this.states = states;
		this.users = users;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> get(Authentication authentication) {
		Long userId = users.requireByUsername(authentication.getName()).getId();
		String payload = states.findById(userId).map(HealthState::getPayload).orElse("{}");
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(payload);
	}

	@PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> save(Authentication authentication, @RequestBody String body) {
		if (body == null || !body.trim().startsWith("{")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Health data must be a JSON object");
		}
		Long userId = users.requireByUsername(authentication.getName()).getId();
		HealthState state = states.findById(userId).orElseGet(HealthState::new);
		state.setUserId(userId);
		state.setPayload(body);
		state.setUpdatedAt(Instant.now());
		states.save(state);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
	}
}

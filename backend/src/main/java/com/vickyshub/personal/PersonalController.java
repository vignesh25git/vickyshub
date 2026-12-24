package com.vickyshub.personal;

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
@RequestMapping("/api/personal")
public class PersonalController {

	private final PersonalStateRepository states;
	private final UserService users;

	public PersonalController(PersonalStateRepository states, UserService users) {
		this.states = states;
		this.users = users;
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> get(Authentication authentication) {
		Long userId = users.requireByUsername(authentication.getName()).getId();
		String payload = states.findById(userId).map(PersonalState::getPayload).orElse("{}");
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(payload);
	}

	@PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> save(Authentication authentication, @RequestBody String body) {
		if (body == null || !body.trim().startsWith("{")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Personal data must be a JSON object");
		}
		Long userId = users.requireByUsername(authentication.getName()).getId();
		PersonalState state = states.findById(userId).orElseGet(PersonalState::new);
		state.setUserId(userId);
		state.setPayload(body);
		state.setUpdatedAt(Instant.now());
		states.save(state);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
	}
}

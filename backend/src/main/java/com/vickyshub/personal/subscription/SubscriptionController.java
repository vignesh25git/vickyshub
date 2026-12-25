package com.vickyshub.personal.subscription;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/personal")
public class SubscriptionController {

	private final SubscriptionService subscriptions;

	public SubscriptionController(SubscriptionService subscriptions) {
		this.subscriptions = subscriptions;
	}

	@GetMapping("/subscriptions")
	public List<SubscriptionDto> list(Authentication authentication) {
		return subscriptions.list(authentication.getName());
	}

	@PostMapping("/subscriptions")
	@ResponseStatus(HttpStatus.CREATED)
	public SubscriptionDto create(Authentication authentication, @RequestBody SubscriptionDto request) {
		return subscriptions.create(authentication.getName(), request);
	}

	@PutMapping("/subscriptions/{code}")
	public SubscriptionDto update(Authentication authentication, @PathVariable String code, @RequestBody SubscriptionDto request) {
		return subscriptions.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/subscriptions/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		subscriptions.delete(authentication.getName(), code);
	}

	@PostMapping("/subscription-renewals")
	@ResponseStatus(HttpStatus.CREATED)
	public SubscriptionRenewalDto createRenewal(Authentication authentication, @RequestBody SubscriptionRenewalDto request) {
		return subscriptions.createRenewal(authentication.getName(), request);
	}

	@PutMapping("/subscription-renewals/{code}")
	public SubscriptionRenewalDto updateRenewal(Authentication authentication, @PathVariable String code, @RequestBody SubscriptionRenewalDto request) {
		return subscriptions.updateRenewal(authentication.getName(), code, request);
	}

	@DeleteMapping("/subscription-renewals/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteRenewal(Authentication authentication, @PathVariable String code) {
		subscriptions.deleteRenewal(authentication.getName(), code);
	}
}

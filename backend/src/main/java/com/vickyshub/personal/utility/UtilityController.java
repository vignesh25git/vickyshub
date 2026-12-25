package com.vickyshub.personal.utility;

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
@RequestMapping("/api/personal/utilities")
public class UtilityController {

	private final UtilityService utilities;

	public UtilityController(UtilityService utilities) {
		this.utilities = utilities;
	}

	@GetMapping
	public List<UtilityDto> list(Authentication authentication) {
		return utilities.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UtilityDto create(Authentication authentication, @RequestBody UtilityDto request) {
		return utilities.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public UtilityDto update(Authentication authentication, @PathVariable String code, @RequestBody UtilityDto request) {
		return utilities.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		utilities.delete(authentication.getName(), code);
	}
}

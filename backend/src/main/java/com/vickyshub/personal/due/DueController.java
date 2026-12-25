package com.vickyshub.personal.due;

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
@RequestMapping("/api/personal/dues")
public class DueController {

	private final DueService dues;

	public DueController(DueService dues) {
		this.dues = dues;
	}

	@GetMapping
	public List<DueDto> list(Authentication authentication) {
		return dues.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public DueDto create(Authentication authentication, @RequestBody DueDto request) {
		return dues.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public DueDto update(Authentication authentication, @PathVariable String code, @RequestBody DueDto request) {
		return dues.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		dues.delete(authentication.getName(), code);
	}
}

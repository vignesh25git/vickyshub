package com.vickyshub.grocery.correction;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/grocery")
public class CorrectionController {

	private final CorrectionService corrections;

	public CorrectionController(CorrectionService corrections) {
		this.corrections = corrections;
	}

	@GetMapping("/corrections")
	public CorrectionResponse corrections(Authentication authentication) {
		return corrections.list(authentication.getName());
	}

	@PostMapping("/corrections/ok")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void markOk(Authentication authentication, @Valid @RequestBody CorrectionOkRequest request) {
		corrections.markOk(authentication.getName(), request.names());
	}

	@DeleteMapping("/corrections/ok")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void clearOk(Authentication authentication) {
		corrections.clearOk(authentication.getName());
	}
}

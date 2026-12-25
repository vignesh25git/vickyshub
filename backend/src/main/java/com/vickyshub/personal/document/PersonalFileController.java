package com.vickyshub.personal.document;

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
@RequestMapping("/api/personal/documents")
public class PersonalFileController {

	private final PersonalFileService files;

	public PersonalFileController(PersonalFileService files) {
		this.files = files;
	}

	@GetMapping
	public List<PersonalFileDto> list(Authentication authentication) {
		return files.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PersonalFileDto create(Authentication authentication, @RequestBody PersonalFileDto request) {
		return files.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public PersonalFileDto update(Authentication authentication, @PathVariable String code, @RequestBody PersonalFileDto request) {
		return files.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		files.delete(authentication.getName(), code);
	}
}

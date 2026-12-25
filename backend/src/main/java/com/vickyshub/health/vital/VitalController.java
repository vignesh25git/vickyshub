package com.vickyshub.health.vital;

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
@RequestMapping("/api/mothers-health/vitals")
public class VitalController {

	private final VitalService vitals;
	private final HealthVitalsBoardService board;

	public VitalController(VitalService vitals, HealthVitalsBoardService board) {
		this.vitals = vitals;
		this.board = board;
	}

	@GetMapping
	public List<VitalDto> list(Authentication authentication) {
		return vitals.list(authentication.getName());
	}

	@GetMapping("/board")
	public HealthVitalsBoardDto board(Authentication authentication) {
		return board.board(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public VitalDto create(Authentication authentication, @RequestBody VitalDto request) {
		return vitals.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public VitalDto update(Authentication authentication, @PathVariable String code, @RequestBody VitalDto request) {
		return vitals.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		vitals.delete(authentication.getName(), code);
	}
}

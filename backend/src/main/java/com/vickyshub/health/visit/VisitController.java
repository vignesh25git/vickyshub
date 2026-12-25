package com.vickyshub.health.visit;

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
@RequestMapping("/api/mothers-health/visits")
public class VisitController {

	private final VisitService visits;
	private final VisitBoardService board;

	public VisitController(VisitService visits, VisitBoardService board) {
		this.visits = visits;
		this.board = board;
	}

	@GetMapping
	public List<VisitDto> list(Authentication authentication) {
		return visits.list(authentication.getName());
	}

	@GetMapping("/board")
	public List<VisitCardDto> board(Authentication authentication) {
		return board.board(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public VisitDto create(Authentication authentication, @RequestBody VisitDto request) {
		return visits.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public VisitDto update(Authentication authentication, @PathVariable String code, @RequestBody VisitDto request) {
		return visits.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		visits.delete(authentication.getName(), code);
	}
}

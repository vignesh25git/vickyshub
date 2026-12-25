package com.vickyshub.personal.todo;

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
@RequestMapping("/api/personal/todos")
public class TodoController {

	private final TodoService todos;

	public TodoController(TodoService todos) {
		this.todos = todos;
	}

	@GetMapping
	public List<TodoDto> list(Authentication authentication) {
		return todos.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TodoDto create(Authentication authentication, @RequestBody TodoDto request) {
		return todos.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public TodoDto update(Authentication authentication, @PathVariable String code, @RequestBody TodoDto request) {
		return todos.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		todos.delete(authentication.getName(), code);
	}
}

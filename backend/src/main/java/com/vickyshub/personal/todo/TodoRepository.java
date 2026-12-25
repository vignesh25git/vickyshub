package com.vickyshub.personal.todo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.todo.Todo;

public interface TodoRepository extends JpaRepository<Todo, Long> {
	java.util.List<Todo> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<Todo> findByUserIdAndCode(Long userId, String code);
}


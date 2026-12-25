package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaDocument;

public interface PersonaDocumentRepository extends JpaRepository<PersonaDocument, Long> {
	java.util.List<PersonaDocument> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}

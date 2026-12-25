package com.vickyshub.personal.document;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.document.PersonalDocument;

public interface PersonalDocumentRepository extends JpaRepository<PersonalDocument, Long> {
	java.util.List<PersonalDocument> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<PersonalDocument> findByUserIdAndCode(Long userId, String code);
}


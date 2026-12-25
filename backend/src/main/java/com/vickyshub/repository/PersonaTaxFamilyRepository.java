package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaTaxFamily;

public interface PersonaTaxFamilyRepository extends JpaRepository<PersonaTaxFamily, Long> {
	java.util.List<PersonaTaxFamily> findByUserIdOrderByIdAsc(Long userId);
	void deleteByUserId(Long userId);
}

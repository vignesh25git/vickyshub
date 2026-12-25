package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonaExpenseSubcategory;

public interface PersonaExpenseSubcategoryRepository extends JpaRepository<PersonaExpenseSubcategory, Long> {
	java.util.List<PersonaExpenseSubcategory> findByUserIdOrderBySortOrderAscIdAsc(Long userId);
	void deleteByUserId(Long userId);
}

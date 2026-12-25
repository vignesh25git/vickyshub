package com.vickyshub.health.medicine;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.health.medicine.Medicine;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
	List<Medicine> findByUserIdOrderByNameAscIdAsc(Long userId);
	java.util.Optional<Medicine> findByUserIdAndCode(Long userId, String code);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
}

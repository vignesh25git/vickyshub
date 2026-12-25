package com.vickyshub.personal.rental;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.rental.Rental;

public interface RentalRepository extends JpaRepository<Rental, Long> {
	java.util.List<Rental> findByUserIdOrderByIdDesc(Long userId);
	void deleteByUserId(Long userId);
	long countByUserId(Long userId);
	java.util.Optional<Rental> findByUserIdAndCode(Long userId, String code);
}


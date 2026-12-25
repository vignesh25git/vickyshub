package com.vickyshub.grocery.correction;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OkPairRepository extends JpaRepository<OkPair, Long> {

	List<OkPair> findByUserId(Long userId);

	void deleteByUserId(Long userId);
}

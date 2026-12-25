package com.vickyshub.grocery.item;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {

	List<Item> findByUserIdOrderByNameAsc(Long userId);

	Optional<Item> findByUserIdAndNameIgnoreCase(Long userId, String name);

	Optional<Item> findByIdAndUserId(Long id, Long userId);

	long countByUserId(Long userId);
}

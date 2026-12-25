package com.vickyshub.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.vickyshub.entity.GroceryPurchase;

public interface GroceryPurchaseRepository extends JpaRepository<GroceryPurchase, Long> {

	@Query("select p from GroceryPurchase p join fetch p.item left join fetch p.store where p.userId = :userId order by p.purchaseDate desc, p.id desc")
	List<GroceryPurchase> findAllForUser(Long userId);

	@Query("select p from GroceryPurchase p join fetch p.item left join fetch p.store where p.userId = :userId and p.purchaseDate = :date order by p.id desc")
	List<GroceryPurchase> findForUserOnDate(Long userId, LocalDate date);

	@Query("select p from GroceryPurchase p join fetch p.item left join fetch p.store where p.userId = :userId and lower(p.item.name) = lower(:name) order by p.purchaseDate asc, p.id asc")
	List<GroceryPurchase> findForUserAndItem(Long userId, String name);

	Optional<GroceryPurchase> findByIdAndUserId(Long id, Long userId);

	long countByUserId(Long userId);

	boolean existsByUserIdAndItem_IdAndPurchaseDateAndPriceAndQtyAndUnit(
			Long userId, Long itemId, LocalDate purchaseDate, java.math.BigDecimal price, java.math.BigDecimal qty, String unit);

	boolean existsByItem_Id(Long itemId);

	boolean existsByStore_Id(Long storeId);
}

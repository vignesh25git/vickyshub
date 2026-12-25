package com.vickyshub.grocery.purchase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

	@Query("select p from Purchase p join fetch p.item left join fetch p.store where p.userId = :userId order by p.purchaseDate desc, p.id desc")
	List<Purchase> findAllForUser(Long userId);

	@Query("select p from Purchase p join fetch p.item left join fetch p.store where p.userId = :userId and p.purchaseDate = :date order by p.id desc")
	List<Purchase> findForUserOnDate(Long userId, LocalDate date);

	@Query("select p from Purchase p join fetch p.item left join fetch p.store where p.userId = :userId and lower(p.item.name) = lower(:name) order by p.purchaseDate asc, p.id asc")
	List<Purchase> findForUserAndItem(Long userId, String name);

	Optional<Purchase> findByIdAndUserId(Long id, Long userId);

	long countByUserId(Long userId);

	@Query("select coalesce(sum(p.price), 0) from Purchase p where p.userId = :userId")
	BigDecimal totalForUser(Long userId);

	boolean existsByUserIdAndItem_IdAndPurchaseDateAndPriceAndQtyAndUnit(
			Long userId, Long itemId, LocalDate purchaseDate, BigDecimal price, BigDecimal qty, String unit);

	boolean existsByItem_Id(Long itemId);

	boolean existsByStore_Id(Long storeId);

	void deleteByUserId(Long userId);
}

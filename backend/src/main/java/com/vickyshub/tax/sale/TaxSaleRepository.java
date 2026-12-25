package com.vickyshub.tax.sale;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.sale.TaxSale;

public interface TaxSaleRepository extends JpaRepository<TaxSale, Long> {
	java.util.List<TaxSale> findByYearIdOrderByIdAsc(Long yearId);
	void deleteByUserId(Long userId);
	void deleteByYearId(Long yearId);

	java.util.Optional<TaxSale> findByUserIdAndId(Long userId, Long id);
	java.util.List<TaxSale> findByUserId(Long userId);
	long countByUserId(Long userId);
}

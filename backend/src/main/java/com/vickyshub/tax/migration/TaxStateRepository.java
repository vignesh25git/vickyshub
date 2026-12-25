package com.vickyshub.tax.migration;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.tax.migration.TaxState;

public interface TaxStateRepository extends JpaRepository<TaxState, Long> {
}

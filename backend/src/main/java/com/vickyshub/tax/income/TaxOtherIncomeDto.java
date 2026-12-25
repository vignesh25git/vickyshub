package com.vickyshub.tax.income;

import java.math.BigDecimal;

public record TaxOtherIncomeDto(Long id, String name, BigDecimal amount, Boolean tta) {
}

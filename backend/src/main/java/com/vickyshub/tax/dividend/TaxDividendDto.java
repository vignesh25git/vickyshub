package com.vickyshub.tax.dividend;

import java.math.BigDecimal;

public record TaxDividendDto(Long id, String source, BigDecimal amount) {
}

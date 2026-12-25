package com.vickyshub.tax.advance;

import java.math.BigDecimal;

public record TaxAdvanceDto(Long id, String due, BigDecimal amount, String note) {
}

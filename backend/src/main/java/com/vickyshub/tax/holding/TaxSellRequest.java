package com.vickyshub.tax.holding;

import java.math.BigDecimal;

public record TaxSellRequest(String key, String date, BigDecimal qty, BigDecimal price, BigDecimal charges) {
}

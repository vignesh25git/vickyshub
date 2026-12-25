package com.vickyshub.tax.definition;

import java.math.BigDecimal;

public record TaxDefinitionDto(BigDecimal monthly, BigDecimal annual, String comment) {
}

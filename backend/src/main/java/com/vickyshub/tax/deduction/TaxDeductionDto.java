package com.vickyshub.tax.deduction;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TaxDeductionDto(BigDecimal a, BigDecimal d, BigDecimal pe) {
}

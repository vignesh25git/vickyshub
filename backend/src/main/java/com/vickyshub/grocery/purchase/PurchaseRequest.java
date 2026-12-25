package com.vickyshub.grocery.purchase;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PurchaseRequest(
		@NotBlank String item,
		@NotNull @DecimalMin("0.00") BigDecimal price,
		@NotNull @DecimalMin("0.001") BigDecimal qty,
		@NotBlank String unit,
		@NotNull LocalDate date,
		String store) {
}

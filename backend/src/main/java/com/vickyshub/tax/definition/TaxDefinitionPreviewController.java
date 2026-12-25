package com.vickyshub.tax.definition;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tax/preview/definition")
public class TaxDefinitionPreviewController {

	@GetMapping
	public TaxDefinitionDto preview(@RequestParam String side, @RequestParam BigDecimal value) {
		BigDecimal amount = value == null ? BigDecimal.ZERO : value.max(BigDecimal.ZERO);
		if ("annual".equals(side)) {
			return new TaxDefinitionDto(amount.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP), amount, "");
		}
		return new TaxDefinitionDto(amount, amount.multiply(BigDecimal.valueOf(12)), "");
	}
}

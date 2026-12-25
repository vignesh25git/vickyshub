package com.vickyshub.tax.holding;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.tax.sale.TaxSaleDto;

@RestController
@RequestMapping("/api/tax/holdings")
public class TaxSellController {

	private final TaxSellService sells;

	public TaxSellController(TaxSellService sells) {
		this.sells = sells;
	}

	@PostMapping("/sell")
	public List<TaxSaleDto> sell(Authentication authentication, @RequestBody TaxSellRequest body) {
		return sells.sell(authentication.getName(), body);
	}
}

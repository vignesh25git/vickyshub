package com.vickyshub.tax.sale;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tax")
public class TaxSaleController {

	private final TaxSaleService sales;

	public TaxSaleController(TaxSaleService sales) {
		this.sales = sales;
	}

	@GetMapping("/sales")
	public List<TaxSaleDto> sales(Authentication authentication, @RequestParam String fy) {
		return sales.sales(authentication.getName(), fy);
	}

	@PostMapping("/years/{fy}/sales")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxSaleDto create(Authentication authentication, @PathVariable String fy, @RequestBody TaxSaleDto body) {
		return sales.createSale(authentication.getName(), fy, body);
	}

	@PutMapping("/sales/{id}")
	public TaxSaleDto update(Authentication authentication, @PathVariable Long id, @RequestBody TaxSaleDto body) {
		return sales.updateSale(authentication.getName(), id, body);
	}

	@DeleteMapping("/sales/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		sales.deleteSale(authentication.getName(), id);
	}
}

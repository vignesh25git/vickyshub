package com.vickyshub.tax.earning;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tax")
public class TaxEarningController {

	private final TaxEarningService earnings;

	public TaxEarningController(TaxEarningService earnings) {
		this.earnings = earnings;
	}

	@GetMapping("/earnings")
	public List<TaxMonthDto> earnings(Authentication authentication, @RequestParam String fy) {
		return earnings.earnings(authentication.getName(), fy);
	}

	@PutMapping("/years/{fy}/months/{index}")
	public TaxMonthDto save(
			Authentication authentication,
			@PathVariable String fy,
			@PathVariable int index,
			@RequestBody TaxMonthDto body) {
		return earnings.saveMonth(authentication.getName(), fy, index, body);
	}
}

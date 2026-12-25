package com.vickyshub.tax.rule;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tax/rules")
public class TaxRuleController {

	private final TaxRuleService rules;

	public TaxRuleController(TaxRuleService rules) {
		this.rules = rules;
	}

	@PutMapping("/{fy}")
	public TaxFyRuleDto save(Authentication authentication, @PathVariable String fy, @RequestBody TaxFyRuleDto body) {
		return rules.saveRule(authentication.getName(), fy, body);
	}

	@DeleteMapping("/{fy}")
	public void delete(Authentication authentication, @PathVariable String fy) {
		rules.deleteRule(authentication.getName(), fy);
	}
}

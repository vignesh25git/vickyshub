package com.vickyshub.tax.definition;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.tax.year.TaxYearDto;

@RestController
@RequestMapping("/api/tax/years/{fy}")
public class TaxDefinitionController {

	private final TaxDefinitionService definitions;

	public TaxDefinitionController(TaxDefinitionService definitions) {
		this.definitions = definitions;
	}

	@PutMapping("/definitions/{component}")
	public TaxDefinitionDto save(
			Authentication authentication,
			@PathVariable String fy,
			@PathVariable String component,
			@RequestBody TaxDefinitionDto body) {
		return definitions.saveDefinition(authentication.getName(), fy, component, body);
	}

	@PostMapping("/apply-definition")
	public TaxYearDto apply(Authentication authentication, @PathVariable String fy) {
		return definitions.applyToOpenMonths(authentication.getName(), fy);
	}
}

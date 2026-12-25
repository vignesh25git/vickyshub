package com.vickyshub.tax.property;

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
public class TaxPropertyController {

	private final TaxPropertyService properties;

	public TaxPropertyController(TaxPropertyService properties) {
		this.properties = properties;
	}

	@GetMapping("/properties")
	public List<TaxPropertyDto> properties(Authentication authentication, @RequestParam String fy) {
		return properties.properties(authentication.getName(), fy);
	}

	@PostMapping("/years/{fy}/properties")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxPropertyDto create(Authentication authentication, @PathVariable String fy, @RequestBody TaxPropertyDto body) {
		return properties.createProperty(authentication.getName(), fy, body);
	}

	@PutMapping("/properties/{id}")
	public TaxPropertyDto update(Authentication authentication, @PathVariable Long id, @RequestBody TaxPropertyDto body) {
		return properties.updateProperty(authentication.getName(), id, body);
	}

	@DeleteMapping("/properties/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		properties.deleteProperty(authentication.getName(), id);
	}
}

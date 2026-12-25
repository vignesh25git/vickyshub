package com.vickyshub.tax.advance;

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
public class TaxAdvanceController {

	private final TaxAdvanceService advances;

	public TaxAdvanceController(TaxAdvanceService advances) {
		this.advances = advances;
	}

	@GetMapping("/advance")
	public List<TaxAdvanceDto> advance(Authentication authentication, @RequestParam String fy) {
		return advances.advance(authentication.getName(), fy);
	}

	@PostMapping("/years/{fy}/advance")
	@ResponseStatus(HttpStatus.CREATED)
	public TaxAdvanceDto create(Authentication authentication, @PathVariable String fy, @RequestBody TaxAdvanceDto body) {
		return advances.createAdvance(authentication.getName(), fy, body);
	}

	@PutMapping("/advance/{id}")
	public TaxAdvanceDto update(Authentication authentication, @PathVariable Long id, @RequestBody TaxAdvanceDto body) {
		return advances.updateAdvance(authentication.getName(), id, body);
	}

	@DeleteMapping("/advance/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		advances.deleteAdvance(authentication.getName(), id);
	}
}

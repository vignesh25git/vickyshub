package com.vickyshub.health.medicine;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mothers-health/medicines")
public class MedicineController {

	private final MedicineService medicines;

	public MedicineController(MedicineService medicines) {
		this.medicines = medicines;
	}

	@GetMapping
	public List<MedicineDto> list(Authentication authentication) {
		return medicines.list(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public MedicineDto create(Authentication authentication, @RequestBody MedicineDto request) {
		return medicines.create(authentication.getName(), request);
	}

	@PutMapping("/{code}")
	public MedicineDto update(Authentication authentication, @PathVariable String code, @RequestBody MedicineDto request) {
		return medicines.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		medicines.delete(authentication.getName(), code);
	}
}

package com.vickyshub.personal.rental;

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
@RequestMapping("/api/personal")
public class RentalController {

	private final RentalService rentals;

	public RentalController(RentalService rentals) {
		this.rentals = rentals;
	}

	@GetMapping("/rentals")
	public List<RentalDto> list(Authentication authentication) {
		return rentals.list(authentication.getName());
	}

	@PostMapping("/rentals")
	@ResponseStatus(HttpStatus.CREATED)
	public RentalDto create(Authentication authentication, @RequestBody RentalDto request) {
		return rentals.create(authentication.getName(), request);
	}

	@PutMapping("/rentals/{code}")
	public RentalDto update(Authentication authentication, @PathVariable String code, @RequestBody RentalDto request) {
		return rentals.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/rentals/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		rentals.delete(authentication.getName(), code);
	}

	@PostMapping("/rent-payments")
	@ResponseStatus(HttpStatus.CREATED)
	public RentPaymentDto createPayment(Authentication authentication, @RequestBody RentPaymentDto request) {
		return rentals.createPayment(authentication.getName(), request);
	}

	@PutMapping("/rent-payments/{code}")
	public RentPaymentDto updatePayment(Authentication authentication, @PathVariable String code, @RequestBody RentPaymentDto request) {
		return rentals.updatePayment(authentication.getName(), code, request);
	}

	@DeleteMapping("/rent-payments/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deletePayment(Authentication authentication, @PathVariable String code) {
		rentals.deletePayment(authentication.getName(), code);
	}
}

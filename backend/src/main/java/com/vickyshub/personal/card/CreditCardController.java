package com.vickyshub.personal.card;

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
public class CreditCardController {

	private final CreditCardService cards;

	public CreditCardController(CreditCardService cards) {
		this.cards = cards;
	}

	@GetMapping("/cards")
	public List<CreditCardDto> list(Authentication authentication) {
		return cards.list(authentication.getName());
	}

	@PostMapping("/cards")
	@ResponseStatus(HttpStatus.CREATED)
	public CreditCardDto create(Authentication authentication, @RequestBody CreditCardDto request) {
		return cards.create(authentication.getName(), request);
	}

	@PutMapping("/cards/{code}")
	public CreditCardDto update(Authentication authentication, @PathVariable String code, @RequestBody CreditCardDto request) {
		return cards.update(authentication.getName(), code, request);
	}

	@DeleteMapping("/cards/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable String code) {
		cards.delete(authentication.getName(), code);
	}

	@PostMapping("/card-payments")
	@ResponseStatus(HttpStatus.CREATED)
	public CcPaymentDto createPayment(Authentication authentication, @RequestBody CcPaymentDto request) {
		return cards.createPayment(authentication.getName(), request);
	}

	@PutMapping("/card-payments/{code}")
	public CcPaymentDto updatePayment(Authentication authentication, @PathVariable String code, @RequestBody CcPaymentDto request) {
		return cards.updatePayment(authentication.getName(), code, request);
	}

	@DeleteMapping("/card-payments/{code}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deletePayment(Authentication authentication, @PathVariable String code) {
		cards.deletePayment(authentication.getName(), code);
	}

	@PostMapping("/card-reviews")
	public CcStatementReviewDto createReview(Authentication authentication, @RequestBody CcStatementReviewDto request) {
		return cards.createReview(authentication.getName(), request);
	}

	@DeleteMapping("/card-reviews/{cardCode}/{periodKey}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteReview(Authentication authentication, @PathVariable String cardCode, @PathVariable String periodKey) {
		cards.deleteReview(authentication.getName(), cardCode, periodKey);
	}
}

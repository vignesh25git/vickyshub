package com.vickyshub.personal.card;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.calc.PersonalCalc;
import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class CreditCardService {

	private final PersonalStore store;
	private final PersonalApply apply;
	private final PersonalCalc calc;

	public CreditCardService(PersonalStore store, PersonalApply apply, PersonalCalc calc) {
		this.store = store;
		this.apply = apply;
		this.calc = calc;
	}

	public List<CreditCardDto> list(String username) {
		return store.document(username).creditCards();
	}

	@Transactional
	public CreditCardDto create(String username, CreditCardDto dto) {
		CreditCard row = new CreditCard();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.card(row, dto);
		return store.mapper().toCard(store.cards.save(row), null, false);
	}

	@Transactional
	public CreditCardDto update(String username, String code, CreditCardDto dto) {
		CreditCard row = store.cards.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Credit card"));
		apply.card(row, dto);
		return store.mapper().toCard(store.cards.save(row), null, false);
	}

	@Transactional
	public void delete(String username, String code) {
		Long userId = store.userId(username);
		CreditCard row = store.cards.findByUserIdAndCode(userId, code).orElseThrow(() -> store.missing("Credit card"));
		store.ccPayments.findByUserIdOrderByIdDesc(userId).stream().filter(pay -> row.getId().equals(pay.getCardId())).forEach(store.ccPayments::delete);
		store.ccReviews.findByUserIdOrderByIdDesc(userId).stream().filter(review -> row.getId().equals(review.getCardId())).forEach(store.ccReviews::delete);
		store.cards.delete(row);
	}

	@Transactional
	public CcPaymentDto createPayment(String username, CcPaymentDto dto) {
		Long userId = store.userId(username);
		CcPayment row = new CcPayment();
		row.setUserId(userId);
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.ccPayment(row, dto, userId);
		CcPayment saved = store.ccPayments.save(row);
		return store.mapper().toCcPayment(saved, store.cardCode(userId, saved.getCardId()));
	}

	@Transactional
	public CcPaymentDto updatePayment(String username, String code, CcPaymentDto dto) {
		Long userId = store.userId(username);
		CcPayment row = store.ccPayments.findByUserIdAndCode(userId, code).orElseThrow(() -> store.missing("Card payment"));
		apply.ccPayment(row, dto, userId);
		CcPayment saved = store.ccPayments.save(row);
		return store.mapper().toCcPayment(saved, store.cardCode(userId, saved.getCardId()));
	}

	@Transactional
	public void deletePayment(String username, String code) {
		store.ccPayments.delete(store.ccPayments.findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> store.missing("Card payment")));
	}

	@Transactional
	public CcStatementReviewDto createReview(String username, CcStatementReviewDto dto) {
		Long userId = store.userId(username);
		CreditCard card = store.cards.findByUserIdAndCode(userId, dto == null ? null : dto.cardId())
				.orElseThrow(() -> store.missing("Credit card"));
		String period = store.mapper().or(dto.periodKey(), calc.currentMonth());
		CcStatementReview row = store.ccReviews.findByUserIdAndCardIdAndPeriodKey(userId, card.getId(), period).orElseGet(CcStatementReview::new);
		row.setUserId(userId);
		row.setCardId(card.getId());
		row.setPeriodKey(period);
		row.setReviewedOn(store.mapper().date(dto.reviewedOn()));
		return store.mapper().toReview(store.ccReviews.save(row), card.getCode());
	}

	@Transactional
	public void deleteReview(String username, String cardCode, String periodKey) {
		Long userId = store.userId(username);
		CreditCard card = store.cards.findByUserIdAndCode(userId, cardCode).orElseThrow(() -> store.missing("Credit card"));
		CcStatementReview row = store.ccReviews.findByUserIdAndCardIdAndPeriodKey(userId, card.getId(), periodKey)
				.orElseThrow(() -> store.missing("Statement review"));
		store.ccReviews.delete(row);
	}
}

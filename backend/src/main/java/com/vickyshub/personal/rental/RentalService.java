package com.vickyshub.personal.rental;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.personal.common.PersonalApply;
import com.vickyshub.personal.common.PersonalStore;

@Service
public class RentalService {

	private final PersonalStore store;
	private final PersonalApply apply;

	public RentalService(PersonalStore store, PersonalApply apply) {
		this.store = store;
		this.apply = apply;
	}

	public List<RentalDto> list(String username) {
		return store.document(username).rentals();
	}

	@Transactional
	public RentalDto create(String username, RentalDto dto) {
		Rental row = new Rental();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.rental(row, dto);
		return store.mapper().toRental(store.rentals.save(row));
	}

	@Transactional
	public RentalDto update(String username, String code, RentalDto dto) {
		Rental row = store.rentals.findByUserIdAndCode(store.userId(username), code).orElseThrow(() -> store.missing("Rental"));
		apply.rental(row, dto);
		return store.mapper().toRental(store.rentals.save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		Long userId = store.userId(username);
		Rental row = store.rentals.findByUserIdAndCode(userId, code).orElseThrow(() -> store.missing("Rental"));
		store.rentPayments.findByUserIdOrderByIdDesc(userId).stream()
				.filter(pay -> row.getId().equals(pay.getRentalId()))
				.forEach(store.rentPayments::delete);
		store.rentals.delete(row);
	}

	@Transactional
	public RentPaymentDto createPayment(String username, RentPaymentDto dto) {
		Long userId = store.userId(username);
		RentPayment row = new RentPayment();
		row.setUserId(userId);
		row.setCode(store.mapper().code(dto == null ? null : dto.id()));
		apply.rentPayment(row, dto, userId);
		RentPayment saved = store.rentPayments.save(row);
		return store.mapper().toRentPayment(saved, store.rentalCode(userId, saved.getRentalId()));
	}

	@Transactional
	public RentPaymentDto updatePayment(String username, String code, RentPaymentDto dto) {
		Long userId = store.userId(username);
		RentPayment row = store.rentPayments.findByUserIdAndCode(userId, code).orElseThrow(() -> store.missing("Rent payment"));
		apply.rentPayment(row, dto, userId);
		RentPayment saved = store.rentPayments.save(row);
		return store.mapper().toRentPayment(saved, store.rentalCode(userId, saved.getRentalId()));
	}

	@Transactional
	public void deletePayment(String username, String code) {
		store.rentPayments.delete(store.rentPayments.findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> store.missing("Rent payment")));
	}
}

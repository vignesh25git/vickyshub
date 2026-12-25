package com.vickyshub.leave.holiday;

import com.vickyshub.exception.ApiException;
import com.vickyshub.leave.common.LeaveMapper;
import com.vickyshub.leave.common.LeaveStore;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HolidayService {

	private final LeaveStore store;
	private final HolidayRepository holidays;
	private final LeaveMapper mapper;

	public HolidayService(LeaveStore store, HolidayRepository holidays, LeaveMapper mapper) {
		this.store = store;
		this.holidays = holidays;
		this.mapper = mapper;
	}

	public List<HolidayDto> list(String username) {
		return store.document(username).holidays();
	}

	@Transactional
	public HolidayDto create(String username, HolidayRequest request) {
		Long userId = store.userId(username);
		if (holidays.findByUserIdAndHolidayDate(userId, LocalDate.parse(request.date())).isPresent()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "A holiday already exists on this date.");
		}
		Holiday row = new Holiday();
		row.setUserId(userId);
		store.applyHoliday(row, request);
		holidays.save(row);
		return mapper.toHoliday(row);
	}

	@Transactional
	public HolidayDto update(String username, Long id, HolidayRequest request) {
		Long userId = store.userId(username);
		Holiday row = holidays.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Holiday not found"));
		holidays.findByUserIdAndHolidayDate(userId, LocalDate.parse(request.date()))
				.filter(other -> !other.getId().equals(id))
				.ifPresent(other -> {
					throw new ApiException(HttpStatus.BAD_REQUEST, "A holiday already exists on this date.");
				});
		store.applyHoliday(row, request);
		holidays.save(row);
		return mapper.toHoliday(row);
	}

	@Transactional
	public void delete(String username, Long id) {
		Long userId = store.userId(username);
		Holiday row = holidays.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Holiday not found"));
		holidays.delete(row);
	}

	@Transactional
	public List<HolidayDto> importHolidays(String username, HolidayImportRequest request) {
		Long userId = store.userId(username);
		String mode = request.mode() == null ? "merge" : request.mode().trim().toLowerCase();
		if ("replace".equals(mode)) {
			holidays.deleteByUserId(userId);
		} else if (!"merge".equals(mode)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Import mode must be merge or replace.");
		}
		if (request.holidays() != null) {
			for (HolidayRequest item : request.holidays()) {
				if (item.date() == null || item.name() == null || item.name().isBlank()) {
					continue;
				}
				LocalDate date = LocalDate.parse(item.date());
				if (holidays.findByUserIdAndHolidayDate(userId, date).isPresent()) {
					continue;
				}
				Holiday row = new Holiday();
				row.setUserId(userId);
				store.applyHoliday(row, item);
				holidays.save(row);
			}
		}
		return holidays.findByUserIdOrderByHolidayDateAsc(userId).stream().map(mapper::toHoliday).toList();
	}
}

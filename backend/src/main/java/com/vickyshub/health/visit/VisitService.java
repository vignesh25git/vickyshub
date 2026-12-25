package com.vickyshub.health.visit;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.health.common.HealthStore;

@Service
public class VisitService {

	private final HealthStore store;

	public VisitService(HealthStore store) {
		this.store = store;
	}

	public List<VisitDto> list(String username) {
		return store.mapper().visits(store.visits().findByUserIdOrderByVisitDateDescIdDesc(store.userId(username)));
	}

	@Transactional
	public VisitDto create(String username, VisitDto dto) {
		requireDate(dto == null ? null : dto.date(), "Visit date is required");
		Visit row = new Visit();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto.id()));
		store.mapper().applyVisit(row, dto);
		return store.mapper().toVisit(store.visits().save(row));
	}

	@Transactional
	public VisitDto update(String username, String code, VisitDto dto) {
		requireDate(dto == null ? null : dto.date(), "Visit date is required");
		Visit row = store.visits().findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Visit not found"));
		store.mapper().applyVisit(row, dto);
		return store.mapper().toVisit(store.visits().save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		Visit row = store.visits().findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Visit not found"));
		store.visits().delete(row);
	}

	@Transactional
	public List<VisitDto> replace(String username, List<VisitDto> list) {
		store.visits().deleteByUserId(store.userId(username));
		if (list != null) {
			for (VisitDto dto : list) {
				if (dto == null || dto.date() == null || dto.date().isBlank()) {
					continue;
				}
				create(username, dto);
			}
		}
		return list(username);
	}

	private void requireDate(String value, String message) {
		if (value == null || value.length() < 10) {
			throw new ApiException(HttpStatus.BAD_REQUEST, message);
		}
	}
}

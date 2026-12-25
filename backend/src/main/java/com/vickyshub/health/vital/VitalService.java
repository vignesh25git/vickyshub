package com.vickyshub.health.vital;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.health.common.HealthStore;

@Service
public class VitalService {

	private final HealthStore store;

	public VitalService(HealthStore store) {
		this.store = store;
	}

	public List<VitalDto> list(String username) {
		return store.vitals().findByUserIdOrderByReadingDateDescIdDesc(store.userId(username)).stream()
				.map(store.mapper()::toVital)
				.toList();
	}

	@Transactional
	public VitalDto create(String username, VitalDto dto) {
		requireDate(dto == null ? null : dto.date(), "Vital date is required");
		Vital row = new Vital();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto.id()));
		store.mapper().applyVital(row, dto);
		return store.mapper().toVital(store.vitals().save(row));
	}

	@Transactional
	public VitalDto update(String username, String code, VitalDto dto) {
		requireDate(dto == null ? null : dto.date(), "Vital date is required");
		Vital row = store.vitals().findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Vital reading not found"));
		store.mapper().applyVital(row, dto);
		return store.mapper().toVital(store.vitals().save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		Vital row = store.vitals().findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Vital reading not found"));
		store.vitals().delete(row);
	}

	@Transactional
	public List<VitalDto> replace(String username, List<VitalDto> list) {
		store.vitals().deleteByUserId(store.userId(username));
		if (list != null) {
			for (VitalDto dto : list) {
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

package com.vickyshub.health.medicine;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.health.common.HealthStore;
import com.vickyshub.health.schedule.ScheduleLog;

@Service
public class MedicineService {

	private final HealthStore store;

	public MedicineService(HealthStore store) {
		this.store = store;
	}

	public List<MedicineDto> list(String username) {
		return store.medicines(store.userId(username)).stream().map(store.mapper()::toMedicine).toList();
	}

	@Transactional
	public MedicineDto create(String username, MedicineDto dto) {
		if (dto == null || dto.name() == null || dto.name().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Medicine name is required");
		}
		Medicine row = new Medicine();
		row.setUserId(store.userId(username));
		row.setCode(store.mapper().code(dto.id()));
		store.mapper().applyMedicine(row, dto);
		return store.mapper().toMedicine(store.medicineRepo().save(row));
	}

	@Transactional
	public MedicineDto update(String username, String code, MedicineDto dto) {
		if (dto == null || dto.name() == null || dto.name().isBlank()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Medicine name is required");
		}
		Medicine row = store.medicineRepo().findByUserIdAndCode(store.userId(username), code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Medicine not found"));
		store.mapper().applyMedicine(row, dto);
		return store.mapper().toMedicine(store.medicineRepo().save(row));
	}

	@Transactional
	public void delete(String username, String code) {
		Long userId = store.userId(username);
		Medicine row = store.medicineRepo().findByUserIdAndCode(userId, code)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Medicine not found"));
		store.schedule().deleteByMedicineId(row.getId());
		store.medicineRepo().delete(row);
	}

	@Transactional
	public List<MedicineDto> replace(String username, List<MedicineDto> list) {
		Long userId = store.userId(username);
		Map<Long, String> oldCodes = store.medicineCodesById(userId);
		List<ScheduleLog> existingLogs = store.schedule().findByUserIdOrderByLogDateAscIdAsc(userId);
		store.schedule().deleteByUserId(userId);
		store.medicineRepo().deleteByUserId(userId);
		Map<String, Long> codeToId = new LinkedHashMap<>();
		if (list != null) {
			for (MedicineDto dto : list) {
				if (dto == null || dto.name() == null || dto.name().isBlank()) {
					continue;
				}
				MedicineDto saved = create(username, dto);
				Medicine row = store.medicineRepo().findByUserIdAndCode(userId, saved.id()).orElseThrow();
				codeToId.put(row.getCode(), row.getId());
			}
		}
		for (ScheduleLog log : existingLogs) {
			String oldCode = oldCodes.get(log.getMedicineId());
			Long mapped = oldCode == null ? null : codeToId.get(oldCode);
			if (mapped == null) {
				continue;
			}
			ScheduleLog copy = new ScheduleLog();
			copy.setUserId(userId);
			copy.setMedicineId(mapped);
			copy.setLogDate(log.getLogDate());
			copy.setSlot(log.getSlot());
			copy.setDose(log.getDose());
			copy.setTakenAt(log.getTakenAt());
			store.schedule().save(copy);
		}
		return list(username);
	}
}

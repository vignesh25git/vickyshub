package com.vickyshub.health.common;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.inventory.InventoryItem;
import com.vickyshub.health.medicine.Medicine;
import com.vickyshub.health.medicine.MedicineDto;
import com.vickyshub.health.schedule.ScheduleDto;
import com.vickyshub.health.schedule.ScheduleLog;
import com.vickyshub.health.visit.Visit;
import com.vickyshub.health.visit.VisitDto;
import com.vickyshub.health.vital.Vital;
import com.vickyshub.health.vital.VitalDto;

@Component
public class HealthMapper {

	public VisitDto toVisit(Visit row) {
		return new VisitDto(
				row.getCode(),
				str(row.getVisitDate()),
				nvl(row.getVisitTime()),
				nvl(row.getHospital()),
				nvl(row.getDoctor()),
				nvl(row.getSpec()),
				nvl(row.getReason()),
				nvl(row.getSymptoms()),
				nvl(row.getDiagnosis()),
				nvl(row.getBp()),
				nvl(row.getSugar()),
				nvl(row.getWeight()),
				nvl(row.getTemp()),
				nvl(row.getO2()),
				nvl(row.getNotes()),
				str(row.getNextReview()),
				row.getCreatedAt() == null ? "" : row.getCreatedAt().toString());
	}

	public MedicineDto toMedicine(Medicine row) {
		return new MedicineDto(
				row.getCode(),
				nvl(row.getName()),
				nvl(row.getStrength()),
				nvl(row.getType()),
				nvl(row.getPurpose()),
				nvl(row.getMorning()),
				nvl(row.getAfternoon()),
				nvl(row.getNight()),
				nvl(row.getTiming()),
				nvl(row.getFrequency()),
				str(row.getStartDate()),
				str(row.getEndDate()),
				nvl(row.getPrescribedBy()),
				nvl(row.getRemarks()),
				nvl(row.getStatus()),
				row.getUpdatedAt() == null ? "" : row.getUpdatedAt().toString());
	}

	public ScheduleDto toSchedule(ScheduleLog row, String medCode) {
		return new ScheduleDto(
				str(row.getLogDate()),
				medCode == null ? "" : medCode,
				row.getSlot(),
				nvl(row.getDose()),
				row.getTakenAt() == null ? "" : row.getTakenAt().toString());
	}

	public InventoryDto toInventory(InventoryItem item, String status, String runOutDate, boolean active) {
		return new InventoryDto(
				item.getCode(),
				item.getMedicineName(),
				item.getQty(),
				item.getMinQty(),
				nvl(item.getUnit()),
				str(item.getPurchaseDate()),
				str(item.getExpiryDate()),
				item.getLastUpdated() == null ? "" : item.getLastUpdated().toString(),
				status,
				runOutDate,
				active);
	}

	public VitalDto toVital(Vital row) {
		return new VitalDto(
				row.getCode(),
				str(row.getReadingDate()),
				nvl(row.getReadingTime()),
				nvl(row.getBp()),
				nvl(row.getSugar()),
				nvl(row.getSpo2()),
				nvl(row.getTemp()),
				nvl(row.getPulse()),
				nvl(row.getComment()),
				row.getCreatedAt() == null ? "" : row.getCreatedAt().toString());
	}

	public void applyVisit(Visit row, VisitDto dto) {
		row.setVisitDate(date(dto.date()));
		row.setVisitTime(blank(dto.time()));
		row.setHospital(blank(dto.hospital()));
		row.setDoctor(blank(dto.doctor()));
		row.setSpec(blank(dto.spec()));
		row.setReason(blank(dto.reason()));
		row.setSymptoms(blank(dto.symptoms()));
		row.setDiagnosis(blank(dto.diagnosis()));
		row.setBp(blank(dto.bp()));
		row.setSugar(blank(dto.sugar()));
		row.setWeight(blank(dto.weight()));
		row.setTemp(blank(dto.temp()));
		row.setO2(blank(dto.o2()));
		row.setNotes(blank(dto.notes()));
		row.setNextReview(date(dto.nextReview()));
		row.setCreatedAt(instant(dto.createdAt()));
	}

	public void applyMedicine(Medicine row, MedicineDto dto) {
		row.setName(dto.name());
		row.setStrength(blank(dto.strength()));
		row.setType(blank(dto.type()));
		row.setPurpose(blank(dto.purpose()));
		row.setMorning(blank(dto.morning()));
		row.setAfternoon(blank(dto.afternoon()));
		row.setNight(blank(dto.night()));
		row.setTiming(blank(dto.timing()));
		row.setFrequency(dto.frequency() == null || dto.frequency().isBlank() ? "daily" : dto.frequency());
		row.setStartDate(date(dto.start()));
		row.setEndDate(date(dto.end()));
		row.setPrescribedBy(blank(dto.prescribedBy()));
		row.setRemarks(blank(dto.remarks()));
		row.setStatus(dto.status() == null || dto.status().isBlank() ? "active" : dto.status());
		row.setUpdatedAt(instant(dto.updatedAt()));
	}

	public void applyInventory(InventoryItem row, InventoryDto dto) {
		row.setMedicineName(dto.med());
		row.setQty(dto.qty() == null ? BigDecimal.ZERO : dto.qty());
		row.setMinQty(dto.minQty() == null ? BigDecimal.valueOf(5) : dto.minQty());
		row.setUnit(blank(dto.unit()));
		row.setPurchaseDate(date(dto.purchase()));
		row.setExpiryDate(date(dto.expiry()));
		row.setLastUpdated(instant(dto.lastUpdated()));
	}

	public void applyVital(Vital row, VitalDto dto) {
		row.setReadingDate(date(dto.date()));
		row.setReadingTime(blank(dto.time()));
		row.setBp(blank(dto.bp()));
		row.setSugar(blank(dto.sugar()));
		row.setSpo2(blank(dto.spo2()));
		row.setTemp(blank(dto.temp()));
		row.setPulse(blank(dto.pulse()));
		row.setComment(blank(dto.comment()));
		row.setCreatedAt(instant(dto.createdAt()));
	}

	public String code(String id) {
		return id == null || id.isBlank() ? Long.toString(System.nanoTime(), 36) : id;
	}

	private String str(LocalDate date) {
		return date == null ? "" : date.toString();
	}

	private String nvl(String value) {
		return value == null ? "" : value;
	}

	private String blank(String value) {
		return value == null || value.isBlank() ? null : value;
	}

	private LocalDate date(String value) {
		if (value == null || value.length() < 10) {
			return null;
		}
		return LocalDate.parse(value.substring(0, 10));
	}

	private Instant instant(String value) {
		if (value == null || value.isBlank()) {
			return Instant.now();
		}
		try {
			return Instant.parse(value);
		}
		catch (RuntimeException ex) {
			return Instant.now();
		}
	}

	public List<VisitDto> visits(List<Visit> rows) {
		return rows.stream().map(this::toVisit).toList();
	}
}

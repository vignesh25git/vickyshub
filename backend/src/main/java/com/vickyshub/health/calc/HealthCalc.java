package com.vickyshub.health.calc;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Component;

import com.vickyshub.health.inventory.InventoryItem;
import com.vickyshub.health.medicine.Medicine;

@Component
public class HealthCalc {

	public static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

	public LocalDate today() {
		return LocalDate.now(ZONE);
	}

	public boolean dueOn(Medicine med, LocalDate date) {
		if (med.getStartDate() != null && date.isBefore(med.getStartDate())) {
			return false;
		}
		if (med.getEndDate() != null && date.isAfter(med.getEndDate())) {
			return false;
		}
		String freq = med.getFrequency() == null ? "daily" : med.getFrequency();
		if ("alternate".equals(freq)) {
			LocalDate ref = med.getStartDate() == null ? LocalDate.of(2024, 1, 1) : med.getStartDate();
			return (date.toEpochDay() - ref.toEpochDay()) % 2 == 0;
		}
		return true;
	}

	public String slotDose(Medicine med, String slot) {
		String value = switch (slot) {
			case "morning" -> med.getMorning();
			case "afternoon" -> med.getAfternoon();
			case "night" -> med.getNight();
			default -> null;
		};
		return value == null || value.isBlank() ? null : value;
	}

	public BigDecimal doseAmount(String val) {
		if (val == null || val.isBlank()) {
			return BigDecimal.ONE;
		}
		String text = val.trim();
		try {
			if (text.contains("/")) {
				String[] parts = text.split("/");
				BigDecimal den = new BigDecimal(parts[1].trim());
				if (den.compareTo(BigDecimal.ZERO) == 0) {
					return BigDecimal.ONE;
				}
				return new BigDecimal(parts[0].trim()).divide(den, 2, RoundingMode.HALF_UP);
			}
			BigDecimal n = new BigDecimal(text);
			return n.compareTo(BigDecimal.ZERO) > 0 ? n : BigDecimal.ONE;
		}
		catch (RuntimeException ex) {
			try {
				double n = Double.parseDouble(text.replaceAll("[^0-9.+-].*$", ""));
				return n > 0 ? BigDecimal.valueOf(n).setScale(2, RoundingMode.HALF_UP) : BigDecimal.ONE;
			}
			catch (RuntimeException ignored) {
				return BigDecimal.ONE;
			}
		}
	}

	public BigDecimal stockDoseAmount(String val) {
		if (val == null || val.isBlank()) {
			return BigDecimal.ZERO;
		}
		return doseAmount(val);
	}

	public BigDecimal dailyDose(Medicine med) {
		BigDecimal sum = BigDecimal.ZERO;
		for (String slot : List.of("morning", "afternoon", "night")) {
			String dose = slotDose(med, slot);
			if (dose != null) {
				sum = sum.add(doseAmount(dose));
			}
		}
		return sum.setScale(2, RoundingMode.HALF_UP);
	}

	public String stockStatus(InventoryItem item) {
		if (item.getQty().compareTo(BigDecimal.ZERO) <= 0) {
			return "out";
		}
		if (item.getQty().compareTo(item.getMinQty()) <= 0) {
			return "low";
		}
		return "ok";
	}

	public boolean isActiveItem(InventoryItem item, List<Medicine> meds) {
		return meds.stream().anyMatch(med -> "active".equals(med.getStatus())
				&& med.getName().trim().equalsIgnoreCase(item.getMedicineName().trim()));
	}

	public String runOutDate(InventoryItem item, List<Medicine> meds) {
		if (item.getQty().compareTo(BigDecimal.ZERO) <= 0) {
			return "out";
		}
		Medicine med = meds.stream()
				.filter(row -> row.getName().trim().equalsIgnoreCase(item.getMedicineName().trim()))
				.findFirst()
				.orElse(null);
		if (med == null || "asneeded".equals(med.getFrequency())) {
			return null;
		}
		BigDecimal daily = dailyDose(med);
		if (daily.compareTo(BigDecimal.ZERO) <= 0) {
			return null;
		}
		BigDecimal remaining = item.getQty();
		LocalDate day = today();
		for (int i = 0; i < 3650; i++) {
			if (med.getEndDate() != null && day.isAfter(med.getEndDate())) {
				return null;
			}
			if (dueOn(med, day)) {
				remaining = remaining.subtract(daily).setScale(2, RoundingMode.HALF_UP);
				if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
					return day.toString();
				}
			}
			day = day.plusDays(1);
		}
		return null;
	}

	public Integer daysUntil(String date) {
		if (date == null || date.length() < 10) {
			return null;
		}
		return (int) (LocalDate.parse(date.substring(0, 10)).toEpochDay() - today().toEpochDay());
	}

	public int completionPct(int done, int total) {
		return total > 0 ? Math.round(done * 100f / total) : 0;
	}

	public String doseUnit(String type) {
		return switch (type == null ? "" : type) {
			case "Tablet" -> "tab";
			case "Capsule" -> "cap";
			case "Syrup", "Nebulizer" -> "ml";
			case "Drops" -> "drops";
			case "Injection" -> "units";
			case "Inhaler" -> "puffs";
			case "Test Strip" -> "strip";
			case "Other" -> "pc";
			default -> "dose";
		};
	}

	public String bpStatus(String str) {
		if (str == null || str.isBlank()) {
			return "";
		}
		String[] parts = str.split("/");
		if (parts.length < 2) {
			return "";
		}
		try {
			double s = Double.parseDouble(parts[0].trim());
			double d = Double.parseDouble(parts[1].trim());
			if (s >= 140 || d >= 90) {
				return "high";
			}
			if (s >= 130 || d >= 80) {
				return "warn";
			}
			return "ok";
		}
		catch (RuntimeException ex) {
			return "";
		}
	}

	public String sugarStatus(String v) {
		return numberStatus(v, n -> n >= 200 ? "high" : n >= 140 ? "warn" : "ok");
	}

	public String spo2Status(String v) {
		return numberStatus(v, n -> n < 90 ? "high" : n < 95 ? "warn" : "ok");
	}

	public String tempStatus(String v) {
		return numberStatus(v, n -> n >= 100.4 ? "high" : n >= 99 ? "warn" : "ok");
	}

	public String pulseStatus(String v) {
		return numberStatus(v, n -> n > 100 || n < 60 ? "high" : n > 90 || n < 65 ? "warn" : "ok");
	}

	public Double parseVital(String field, String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			if ("bp".equals(field)) {
				String[] parts = value.split("/");
				return Double.parseDouble(parts[0].trim());
			}
			return Double.parseDouble(value.trim());
		}
		catch (RuntimeException ex) {
			return null;
		}
	}

	public int chartHeight(double value, double min, double max) {
		double range = max - min;
		if (range == 0) {
			range = 1;
		}
		return Math.max(6, (int) Math.round(((value - min) / range) * 150));
	}

	private String numberStatus(String v, java.util.function.Function<Double, String> classify) {
		if (v == null || v.isBlank()) {
			return "";
		}
		try {
			return classify.apply(Double.parseDouble(v.trim()));
		}
		catch (RuntimeException ex) {
			return "";
		}
	}
}

package com.vickyshub.health.vital;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.vickyshub.health.calc.HealthCalc;
import com.vickyshub.health.common.HealthStore;

@Service
public class HealthVitalsBoardService {

	private final HealthStore store;

	public HealthVitalsBoardService(HealthStore store) {
		this.store = store;
	}

	public HealthVitalsBoardDto board(String username) {
		HealthCalc calc = store.calc();
		List<VitalDto> all = store.vitals().findByUserIdOrderByReadingDateDescIdDesc(store.userId(username)).stream()
				.map(store.mapper()::toVital)
				.sorted(Comparator.comparing((VitalDto row) -> nvl(row.date()) + nvl(row.time())).reversed())
				.toList();
		List<HealthVitalRowDto> readings = all.stream().map(this::row).toList();
		return new HealthVitalsBoardDto(summary(all), charts(all, calc), readings, stats(all, calc));
	}

	private HealthVitalRowDto row(VitalDto vital) {
		HealthCalc calc = store.calc();
		return new HealthVitalRowDto(
				vital.id(), vital.date(), vital.time(), vital.bp(), vital.sugar(), vital.spo2(), vital.temp(), vital.pulse(),
				vital.comment(), calc.bpStatus(vital.bp()), calc.sugarStatus(vital.sugar()), calc.spo2Status(vital.spo2()),
				calc.tempStatus(vital.temp()), calc.pulseStatus(vital.pulse()));
	}

	private List<HealthVitalSummaryDto> summary(List<VitalDto> all) {
		return List.of(
				latest(all, "bp", "mmHg", VitalDto::bp, store.calc()::bpStatus),
				latest(all, "sugar", "mg/dL", VitalDto::sugar, store.calc()::sugarStatus),
				latest(all, "spo2", "%", VitalDto::spo2, store.calc()::spo2Status),
				latest(all, "temp", "°F", VitalDto::temp, store.calc()::tempStatus),
				latest(all, "pulse", "bpm", VitalDto::pulse, store.calc()::pulseStatus));
	}

	private HealthVitalSummaryDto latest(
			List<VitalDto> all, String field, String unit,
			java.util.function.Function<VitalDto, String> value,
			java.util.function.Function<String, String> status) {
		VitalDto row = all.stream().filter(item -> value.apply(item) != null && !value.apply(item).isBlank()).findFirst().orElse(null);
		if (row == null) {
			return new HealthVitalSummaryDto(field, "", unit, "", "", "");
		}
		return new HealthVitalSummaryDto(field, value.apply(row), unit, row.date(), row.time(), status.apply(value.apply(row)));
	}

	private List<HealthVitalChartDto> charts(List<VitalDto> all, HealthCalc calc) {
		List<VitalDto> last20 = new ArrayList<>(all.stream().limit(20).toList());
		java.util.Collections.reverse(last20);
		return List.of(
				chart("bp", "BP Trend (Systolic)", last20, calc, 180, 60),
				chart("sugar", "Sugar Trend", last20, calc, 300, 40),
				chart("spo2", "SpO2 Trend", last20, calc, 100, 80),
				chart("temp", "Temp Trend", last20, calc, 104, 96),
				chart("pulse", "Pulse Trend", last20, calc, 130, 50));
	}

	private HealthVitalChartDto chart(String field, String label, List<VitalDto> last20, HealthCalc calc, double maxHint, double minHint) {
		List<VitalDto> pts = last20.stream().filter(row -> valueOf(row, field) != null && !valueOf(row, field).isBlank()).toList();
		if (pts.size() > 16) {
			pts = pts.subList(pts.size() - 16, pts.size());
		}
		List<Double> vals = pts.stream().map(row -> calc.parseVital(field, valueOf(row, field))).filter(v -> v != null).toList();
		double mx = Math.max(vals.stream().mapToDouble(Double::doubleValue).max().orElse(maxHint), maxHint);
		double mn = Math.min(vals.stream().mapToDouble(Double::doubleValue).min().orElse(minHint), minHint);
		List<HealthVitalChartPointDto> points = new ArrayList<>();
		for (VitalDto row : pts) {
			Double value = calc.parseVital(field, valueOf(row, field));
			if (value == null) {
				continue;
			}
			String date = nvl(row.date());
			points.add(new HealthVitalChartPointDto(date, date.length() >= 10 ? date.substring(5) : date, value, calc.chartHeight(value, mn, mx)));
		}
		return new HealthVitalChartDto(field, label, points);
	}

	private List<HealthVitalStatDto> stats(List<VitalDto> all, HealthCalc calc) {
		List<HealthVitalStatDto> rows = new ArrayList<>();
		addStat(rows, "BP (Systolic)", all.stream().map(row -> calc.parseVital("bp", row.bp())).filter(v -> v != null).toList(), "mmHg");
		addStat(rows, "Blood Sugar", nums(all, VitalDto::sugar), "mg/dL");
		addStat(rows, "SpO2", nums(all, VitalDto::spo2), "%");
		addStat(rows, "Temperature", nums(all, VitalDto::temp), "°F");
		addStat(rows, "Pulse Rate", nums(all, VitalDto::pulse), "bpm");
		return rows;
	}

	private void addStat(List<HealthVitalStatDto> rows, String label, List<Double> vals, String unit) {
		if (vals.isEmpty()) {
			return;
		}
		double min = vals.stream().mapToDouble(Double::doubleValue).min().orElse(0);
		double max = vals.stream().mapToDouble(Double::doubleValue).max().orElse(0);
		double avg = vals.stream().mapToDouble(Double::doubleValue).average().orElse(0);
		rows.add(new HealthVitalStatDto(label, vals.size(), trim(vals.get(0)), trim(min), trim(max), String.format("%.1f", avg), unit));
	}

	private List<Double> nums(List<VitalDto> all, java.util.function.Function<VitalDto, String> field) {
		return all.stream().map(field).filter(v -> v != null && !v.isBlank()).map(v -> {
			try {
				return Double.parseDouble(v.trim());
			}
			catch (RuntimeException ex) {
				return null;
			}
		}).filter(v -> v != null).toList();
	}

	private String valueOf(VitalDto row, String field) {
		return switch (field) {
			case "bp" -> row.bp();
			case "sugar" -> row.sugar();
			case "spo2" -> row.spo2();
			case "temp" -> row.temp();
			case "pulse" -> row.pulse();
			default -> "";
		};
	}

	private String trim(double value) {
		return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
	}

	private String nvl(String value) {
		return value == null ? "" : value;
	}
}

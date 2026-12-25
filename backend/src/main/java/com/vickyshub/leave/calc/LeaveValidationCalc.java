package com.vickyshub.leave.calc;

import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveForecastPointDto;
import com.vickyshub.leave.dashboard.LeavePlanningSnapshotDto;
import com.vickyshub.leave.dashboard.LeaveRangeAnalysisDto;
import com.vickyshub.leave.dashboard.LeaveTakenDto;
import com.vickyshub.leave.dashboard.LeaveValidationDto;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import com.vickyshub.leave.setting.SettingsDto;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class LeaveValidationCalc {
	private final LeaveDayCalc days;
	private final LeaveBalanceCalc balanceCalc;

	public LeaveValidationCalc(
			LeaveDayCalc days,
			LeaveBalanceCalc balanceCalc) {
		this.days = days;
		this.balanceCalc = balanceCalc;
	}

	public LeaveValidationDto validateActual(LeaveDocumentDto data, String id, String date, String type, boolean halfDay) {
		List<String> errors = new ArrayList<>();
		List<String> warnings = new ArrayList<>();
		if (date == null || date.isBlank()) {
			errors.add("Date is required.");
		}
		if (!List.of("CL", "EL", "SL").contains(type)) {
			errors.add("Invalid leave type.");
		}
		if (date != null && !date.isBlank()) {
			int year = data.settings().year();
			if (!date.startsWith(String.valueOf(year))) {
				warnings.add("Date is outside settings year " + year + ".");
			}
			if (days.isNonWorkingDay(date, data)) {
				String kind = days.isHoliday(date, data.holidays()) ? "a public holiday" : "a weekend";
				warnings.add("Selected date is " + kind + ".");
			}
			boolean sameDay = data.actualLeaves().stream()
					.anyMatch(l -> date.equals(l.date()) && (id == null || !id.equals(l.id())));
			if (sameDay) {
				errors.add("An actual leave already exists on this date.");
			}
		}
		double cost = halfDay ? 0.5 : 1;
		LocalDate asOf = date == null || date.isBlank() ? LocalDate.now() : LocalDate.parse(date);
		LeaveBalancesDto balances = balanceCalc.balances(data, asOf, id);
		double before = available(balances, type);
		double after = LeaveDayCalc.roundHalf(before - cost);
		if (after < -1e-9) {
			errors.add("Insufficient " + type + " balance (available " + trim(before) + ", need " + trim(cost) + ").");
		}
		if ("SL".equals(type) && balances.SL().available() > data.settings().slMax()) {
			errors.add("Sick leave cannot exceed maximum of " + trim(data.settings().slMax()) + " days.");
		}
		return new LeaveValidationDto(errors.isEmpty(), errors, warnings, null, before, after, cost);
	}

	public LeaveValidationDto validatePlanned(
			LeaveDocumentDto data, String id, String startDate, String endDate, String type, String status, boolean halfDay) {
		List<String> errors = new ArrayList<>();
		List<String> warnings = new ArrayList<>();
		if (startDate == null || startDate.isBlank() || endDate == null || endDate.isBlank()) {
			errors.add("Start and end dates are required.");
		}
		if (startDate != null && endDate != null && endDate.compareTo(startDate) < 0) {
			errors.add("End date cannot be before start date.");
		}
		if (halfDay && startDate != null && endDate != null && !startDate.equals(endDate)) {
			errors.add("Half day applies only when start and end are the same date.");
		}
		LeaveRangeAnalysisDto analysis = startDate != null && endDate != null && endDate.compareTo(startDate) >= 0
				? days.analyzeDateRange(startDate, endDate, data, halfDay)
				: days.analyzeDateRange("", "", data, false);
		if (analysis.chargeable() <= 0 && startDate != null && endDate != null && endDate.compareTo(startDate) >= 0) {
			warnings.add("No working days in this range (all weekends/holidays).");
		}
		if (analysis.holidayOverlap() > 0) {
			warnings.add("Overlaps " + analysis.holidayOverlap() + " holiday(s)"
					+ (analysis.holidayNames().isEmpty() ? "." : ": " + String.join(", ", analysis.holidayNames())));
		}
		if (startDate != null && endDate != null) {
			long plannedHits = data.plannedLeaves().stream()
					.filter(days::isActivePlan)
					.filter(p -> id == null || !id.equals(p.id()))
					.filter(p -> startDate.compareTo(p.endDate()) <= 0 && p.startDate().compareTo(endDate) <= 0)
					.count();
			if (plannedHits > 0) {
				errors.add("Overlaps " + plannedHits + " existing planned leave(s).");
			}
			long actualHits = data.actualLeaves().stream()
					.filter(l -> l.date().compareTo(startDate) >= 0 && l.date().compareTo(endDate) <= 0)
					.count();
			if (actualHits > 0) {
				warnings.add("Overlaps " + actualHits + " recorded actual leave day(s).");
			}
		}
		LeaveBalancesDto balances = balanceCalc.balances(data, LocalDate.now(), null);
		double before = available(balances, type);
		double after = LeaveDayCalc.roundHalf(before - analysis.chargeable());
		if (!List.of("Cancelled", "Taken", "Not Taken").contains(status == null ? "Planned" : status) && after < -1e-9) {
			warnings.add("Exceeds available " + type + " balance (available " + trim(before) + ", need "
					+ trim(analysis.chargeable()) + ").");
		}
		return new LeaveValidationDto(errors.isEmpty(), errors, warnings, analysis, before, after, analysis.chargeable());
	}

	private double available(LeaveBalancesDto balances, String type) {
		if ("CL".equals(type)) {
			return balances.CL().available();
		}
		if ("EL".equals(type)) {
			return balances.EL().available();
		}
		if ("SL".equals(type)) {
			return balances.SL().available();
		}
		return 0;
	}

	private String trim(double value) {
		return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
	}
}

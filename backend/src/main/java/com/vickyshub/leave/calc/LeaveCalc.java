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
public class LeaveCalc {

	public static double roundHalf(double n) {
		return Math.round(n * 2.0) / 2.0;
	}

	public boolean isWeekend(LocalDate date, List<Integer> weekends) {
		List<Integer> days = weekends == null || weekends.isEmpty() ? List.of(0, 6) : weekends;
		int dow = date.getDayOfWeek().getValue() % 7;
		return days.contains(dow);
	}

	public boolean isHoliday(String iso, List<HolidayDto> holidays) {
		return holidays != null && holidays.stream().anyMatch(h -> iso.equals(h.date()));
	}

	public boolean isNonWorkingDay(String iso, LeaveDocumentDto data) {
		return isWeekend(LocalDate.parse(iso), data.settings().weekends()) || isHoliday(iso, data.holidays());
	}

	public boolean isActivePlan(PlannedLeaveDto plan) {
		if (plan == null) {
			return false;
		}
		String status = plan.status() == null ? "Planned" : plan.status();
		return !List.of("Cancelled", "Taken", "Not Taken").contains(status);
	}

	public LeaveRangeAnalysisDto analyzeDateRange(String startISO, String endISO, LeaveDocumentDto data, boolean halfDay) {
		if (startISO == null || endISO == null || startISO.isBlank() || endISO.isBlank() || endISO.compareTo(startISO) < 0) {
			return new LeaveRangeAnalysisDto(0, 0, 0, 0, 0, List.of(), List.of(), List.of(), 0);
		}
		List<Integer> weekends = data.settings().weekends();
		List<String> holidayNames = new ArrayList<>();
		List<String> workingDates = new ArrayList<>();
		List<String> allDates = new ArrayList<>();
		int calendarDays = 0;
		int weekendOverlap = 0;
		int holidayOverlap = 0;
		int working = 0;
		LocalDate cursor = LocalDate.parse(startISO);
		LocalDate end = LocalDate.parse(endISO);
		while (!cursor.isAfter(end)) {
			String iso = cursor.toString();
			calendarDays += 1;
			allDates.add(iso);
			boolean weekend = isWeekend(cursor, weekends);
			boolean holiday = isHoliday(iso, data.holidays());
			if (weekend) {
				weekendOverlap += 1;
			}
			if (holiday) {
				holidayOverlap += 1;
				data.holidays().stream().filter(h -> iso.equals(h.date())).findFirst()
						.ifPresent(h -> holidayNames.add(h.name()));
			}
			if (!weekend && !holiday) {
				working += 1;
				workingDates.add(iso);
			}
			cursor = cursor.plusDays(1);
		}
		double chargeable = working;
		double total = calendarDays;
		if (halfDay) {
			if (!startISO.equals(endISO)) {
				chargeable = working;
			} else if (working == 1) {
				chargeable = 0.5;
				total = 0.5;
			} else {
				chargeable = 0;
				total = 0.5;
			}
		}
		return new LeaveRangeAnalysisDto(
				total, calendarDays, chargeable, weekendOverlap, holidayOverlap,
				workingDates, allDates, holidayNames, chargeable);
	}

	public int monthsAccruedAfter(LocalDate asOfDate, LocalDate untilDate, int year) {
		int count = 0;
		LocalDate cursor = asOfDate.plusMonths(1).withDayOfMonth(1);
		while (!cursor.isAfter(untilDate) && cursor.getYear() == year) {
			count += 1;
			cursor = cursor.plusMonths(1).withDayOfMonth(1);
		}
		return count;
	}

	public LeaveTakenDto takenByType(LeaveDocumentDto data, int year) {
		double cl = 0;
		double el = 0;
		double sl = 0;
		for (ActualLeaveDto leave : data.actualLeaves()) {
			if (leave.date() == null || !leave.date().startsWith(String.valueOf(year))) {
				continue;
			}
			double days = leave.halfDay() ? 0.5 : 1;
			if ("CL".equals(leave.type())) {
				cl = roundHalf(cl + days);
			} else if ("EL".equals(leave.type())) {
				el = roundHalf(el + days);
			} else if ("SL".equals(leave.type())) {
				sl = roundHalf(sl + days);
			}
		}
		return new LeaveTakenDto(cl, el, sl, roundHalf(cl + el + sl));
	}

	public LeaveBalancesDto balances(LeaveDocumentDto data, LocalDate asOf, String excludeActualId) {
		SettingsDto settings = data.settings();
		int year = settings.year();
		var opening = settings.openingBalances();
		String asOfISO = opening.asOf() == null ? year + "-01-01" : opening.asOf();
		LocalDate asOfDate = LocalDate.parse(asOfISO);
		int monthsAfter = monthsAccruedAfter(asOfDate, asOf, year);

		double usedCL = 0;
		double usedEL = 0;
		double usedSL = 0;
		for (ActualLeaveDto leave : data.actualLeaves()) {
			if (leave.date() == null || !leave.date().startsWith(String.valueOf(year))) {
				continue;
			}
			if (leave.date().compareTo(asOfISO) <= 0 && (leave.fromPlanId() == null || leave.fromPlanId().isBlank())) {
				continue;
			}
			if (excludeActualId != null && excludeActualId.equals(leave.id())) {
				continue;
			}
			double days = leave.halfDay() ? 0.5 : 1;
			if ("CL".equals(leave.type())) {
				usedCL = roundHalf(usedCL + days);
			} else if ("EL".equals(leave.type())) {
				usedEL = roundHalf(usedEL + days);
			} else if ("SL".equals(leave.type())) {
				usedSL = roundHalf(usedSL + days);
			}
		}

		boolean carryEnabled = settings.carryForward();
		double broughtForward = carryEnabled ? opening.elCarry() : 0;
		double accruedEL = roundHalf(monthsAfter * settings.elAccrual());
		double currentYearEarned = roundHalf(opening.elYear() + accruedEL);
		double totalEarnedEL = roundHalf(broughtForward + currentYearEarned);
		double usedFromCarry = roundHalf(Math.min(usedEL, broughtForward));
		double usedFromCurrent = roundHalf(Math.max(0, usedEL - usedFromCarry));
		double carryRemaining = roundHalf(Math.max(0, broughtForward - usedFromCarry));
		double currentRemaining = roundHalf(Math.max(0, currentYearEarned - usedFromCurrent));
		double elAvailable = roundHalf(carryRemaining + currentRemaining);

		double clStarting = opening.clAvailable();
		double clAvailable = roundHalf(Math.max(0, clStarting - usedCL));

		double slMax = settings.slMax() == 0 ? 18 : settings.slMax();
		double slAccrual = settings.slAccrual();
		String slAsOfISO = opening.slAsOf() == null ? asOfISO : opening.slAsOf();
		LocalDate slAsOfDate = LocalDate.parse(slAsOfISO);
		double slBalance = opening.slAvailable();
		double slEarned = slBalance;
		double slUsed = 0;
		String untilISO = asOf.toString();

		List<ActualLeaveDto> slLeaves = data.actualLeaves().stream()
				.filter(l -> "SL".equals(l.type()) && l.date() != null && l.date().startsWith(String.valueOf(year)))
				.filter(l -> l.date().compareTo(slAsOfISO) > 0)
				.filter(l -> excludeActualId == null || !excludeActualId.equals(l.id()))
				.sorted((a, b) -> a.date().compareTo(b.date()))
				.toList();

		String slAsOfMonthPrefix = YearMonth.from(slAsOfDate).toString();
		for (ActualLeaveDto leave : slLeaves) {
			if (leave.date().startsWith(slAsOfMonthPrefix) && leave.date().compareTo(slAsOfISO) > 0
					&& leave.date().compareTo(untilISO) <= 0) {
				double days = leave.halfDay() ? 0.5 : 1;
				slUsed = roundHalf(slUsed + days);
				slBalance = roundHalf(slBalance - days);
			}
		}

		LocalDate slCursor = slAsOfDate.plusMonths(1).withDayOfMonth(1);
		while (slCursor.getYear() == year && !slCursor.isAfter(asOf)) {
			if (slBalance < slMax - 1e-9) {
				double credit = Math.min(slAccrual, roundHalf(slMax - slBalance));
				slBalance = roundHalf(slBalance + credit);
				slEarned = roundHalf(slEarned + credit);
			}
			String monthPrefix = YearMonth.from(slCursor).toString();
			for (ActualLeaveDto leave : slLeaves) {
				if (leave.date().startsWith(monthPrefix) && leave.date().compareTo(untilISO) <= 0) {
					double days = leave.halfDay() ? 0.5 : 1;
					slUsed = roundHalf(slUsed + days);
					slBalance = roundHalf(slBalance - days);
				}
			}
			slCursor = slCursor.plusMonths(1).withDayOfMonth(1);
		}

		double slAvailable = roundHalf(Math.max(0, Math.min(slMax, slBalance)));
		double slEarnedReported = roundHalf(Math.min(slMax, slEarned));
		double slTakenYtd = roundHalf(data.actualLeaves().stream()
				.filter(l -> "SL".equals(l.type()) && l.date() != null && l.date().startsWith(String.valueOf(year)))
				.mapToDouble(l -> l.halfDay() ? 0.5 : 1)
				.sum());

		double totalEarned = roundHalf(clStarting + totalEarnedEL + slEarnedReported);
		double totalUsed = roundHalf(usedCL + usedEL + slUsed);
		double totalAvailable = roundHalf(clAvailable + elAvailable + slAvailable);
		double utilization = totalEarned > 0 ? roundHalf((totalUsed / totalEarned) * 100) : 0;

		return new LeaveBalancesDto(
				asOf.toString(),
				asOfISO,
				monthsAfter,
				accruedEL,
				new LeaveBalancesDto.Cl(clStarting, usedCL, clAvailable),
				new LeaveBalancesDto.El(
						roundHalf(broughtForward), currentYearEarned, opening.elYear(), accruedEL, totalEarnedEL,
						usedEL, usedFromCarry, usedFromCurrent, carryRemaining, currentRemaining, elAvailable, carryEnabled),
				new LeaveBalancesDto.Sl(
						slEarnedReported, slUsed, slTakenYtd, slAvailable, slMax, slAvailable >= slMax - 1e-9,
						opening.slAvailable(), slAsOfISO),
				new LeaveBalancesDto.Total(totalAvailable, totalUsed, totalEarned, utilization));
	}

	public LeavePlanningSnapshotDto planningSnapshot(LeaveDocumentDto data, LocalDate today) {
		String start = YearMonth.from(today) + "-01";
		LeaveBalancesDto balances = balances(data, today, null);
		int planCount = 0;
		double plannedDays = 0;
		double plannedEL = 0;
		double plannedCL = 0;
		double plannedSL = 0;
		for (PlannedLeaveDto plan : data.plannedLeaves()) {
			if (!isActivePlan(plan) || plan.endDate() == null || plan.endDate().compareTo(start) < 0) {
				continue;
			}
			LeaveRangeAnalysisDto analysis = analyzeDateRange(plan.startDate(), plan.endDate(), data, plan.halfDay());
			double days = 0;
			if (plan.halfDay() && analysis.chargeable() == 0.5) {
				if (plan.startDate().compareTo(start) >= 0) {
					days = 0.5;
				}
			} else {
				days = analysis.workingDates().stream().filter(iso -> iso.compareTo(start) >= 0).count();
			}
			if (days <= 0) {
				continue;
			}
			planCount += 1;
			plannedDays = roundHalf(plannedDays + days);
			if ("EL".equals(plan.type())) {
				plannedEL = roundHalf(plannedEL + days);
			}
			if ("CL".equals(plan.type())) {
				plannedCL = roundHalf(plannedCL + days);
			}
			if ("SL".equals(plan.type())) {
				plannedSL = roundHalf(plannedSL + days);
			}
		}
		double carryNow = balances.EL().carryRemaining();
		double currentNow = balances.EL().currentRemaining();
		double fromCarry = roundHalf(Math.min(plannedEL, carryNow));
		double fromCurrent = roundHalf(Math.max(0, plannedEL - fromCarry));
		double carryAfter = roundHalf(Math.max(0, carryNow - fromCarry));
		double currentAfter = roundHalf(Math.max(0, currentNow - fromCurrent));
		return new LeavePlanningSnapshotDto(
				start, planCount, plannedDays, plannedEL, plannedCL, plannedSL,
				carryNow, carryAfter, currentAfter, balances.EL().available(), roundHalf(carryAfter + currentAfter));
	}

	public List<LeaveForecastPointDto> forecast(LeaveDocumentDto data, int monthsAhead, LocalDate asOf) {
		List<LeaveForecastPointDto> points = new ArrayList<>();
		LocalDate start = asOf.withDayOfMonth(1);
		for (int i = 0; i <= monthsAhead; i++) {
			LocalDate pointDate = start.plusMonths(i);
			LocalDate asOfPoint = i == 0 ? asOf : pointDate.withDayOfMonth(pointDate.lengthOfMonth());
			LeaveBalancesDto balances = balances(data, asOfPoint, null);
			double elAvail = balances.EL().available();
			double clAvail = balances.CL().available();
			double slAvail = balances.SL().available();
			for (PlannedLeaveDto plan : data.plannedLeaves()) {
				if (!isActivePlan(plan) || plan.startDate().compareTo(asOfPoint.toString()) > 0) {
					continue;
				}
				LeaveRangeAnalysisDto analysis = analyzeDateRange(plan.startDate(), plan.endDate(), data, plan.halfDay());
				if ("CL".equals(plan.type())) {
					clAvail = roundHalf(clAvail - analysis.working());
				}
				if ("EL".equals(plan.type())) {
					elAvail = roundHalf(elAvail - analysis.working());
				}
				if ("SL".equals(plan.type())) {
					slAvail = roundHalf(slAvail - analysis.working());
				}
			}
			String label = pointDate.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
					+ " " + String.valueOf(pointDate.getYear()).substring(2);
			points.add(new LeaveForecastPointDto(
					label,
					pointDate.getYear(),
					pointDate.getMonthValue(),
					Math.max(0, clAvail),
					Math.max(0, elAvail),
					Math.max(0, slAvail),
					Math.max(0, roundHalf(clAvail + elAvail + slAvail)),
					balances.EL().earned(),
					balances.SL().earned()));
		}
		return points;
	}

	public double yearEndElCarry(LeaveDocumentDto data, int fromYear) {
		SettingsDto settings = data.settings();
		LeaveDocumentDto temp = new LeaveDocumentDto(
				new SettingsDto(
						fromYear, settings.clAllocation(), settings.elAccrual(), settings.slAccrual(), settings.slMax(),
						settings.carryForward(), settings.elBroughtForward(), settings.weekends(), settings.theme(),
						settings.colors(), settings.openingBalances()),
				data.holidays(), data.plannedLeaves(), data.actualLeaves(), data.dayNotes(), data.empty());
		return balances(temp, LocalDate.of(fromYear, 12, 31), null).EL().available();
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
			if (isNonWorkingDay(date, data)) {
				String kind = isHoliday(date, data.holidays()) ? "a public holiday" : "a weekend";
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
		LeaveBalancesDto balances = balances(data, asOf, id);
		double before = available(balances, type);
		double after = roundHalf(before - cost);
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
				? analyzeDateRange(startDate, endDate, data, halfDay)
				: analyzeDateRange("", "", data, false);
		if (analysis.chargeable() <= 0 && startDate != null && endDate != null && endDate.compareTo(startDate) >= 0) {
			warnings.add("No working days in this range (all weekends/holidays).");
		}
		if (analysis.holidayOverlap() > 0) {
			warnings.add("Overlaps " + analysis.holidayOverlap() + " holiday(s)"
					+ (analysis.holidayNames().isEmpty() ? "." : ": " + String.join(", ", analysis.holidayNames())));
		}
		if (startDate != null && endDate != null) {
			long plannedHits = data.plannedLeaves().stream()
					.filter(this::isActivePlan)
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
		LeaveBalancesDto balances = balances(data, LocalDate.now(), null);
		double before = available(balances, type);
		double after = roundHalf(before - analysis.chargeable());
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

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
public class LeaveBalanceCalc {
	private final LeaveDayCalc days;

	public LeaveBalanceCalc(
			LeaveDayCalc days) {
		this.days = days;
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
				cl = LeaveDayCalc.roundHalf(cl + days);
			} else if ("EL".equals(leave.type())) {
				el = LeaveDayCalc.roundHalf(el + days);
			} else if ("SL".equals(leave.type())) {
				sl = LeaveDayCalc.roundHalf(sl + days);
			}
		}
		return new LeaveTakenDto(cl, el, sl, LeaveDayCalc.roundHalf(cl + el + sl));
	}

	public LeaveBalancesDto balances(LeaveDocumentDto data, LocalDate asOf, String excludeActualId) {
		SettingsDto settings = data.settings();
		int year = settings.year();
		var opening = settings.openingBalances();
		String asOfISO = opening.asOf() == null ? year + "-01-01" : opening.asOf();
		LocalDate asOfDate = LocalDate.parse(asOfISO);
		int monthsAfter = days.monthsAccruedAfter(asOfDate, asOf, year);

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
				usedCL = LeaveDayCalc.roundHalf(usedCL + days);
			} else if ("EL".equals(leave.type())) {
				usedEL = LeaveDayCalc.roundHalf(usedEL + days);
			} else if ("SL".equals(leave.type())) {
				usedSL = LeaveDayCalc.roundHalf(usedSL + days);
			}
		}

		boolean carryEnabled = settings.carryForward();
		double broughtForward = carryEnabled ? opening.elCarry() : 0;
		double accruedEL = LeaveDayCalc.roundHalf(monthsAfter * settings.elAccrual());
		double currentYearEarned = LeaveDayCalc.roundHalf(opening.elYear() + accruedEL);
		double totalEarnedEL = LeaveDayCalc.roundHalf(broughtForward + currentYearEarned);
		double usedFromCarry = LeaveDayCalc.roundHalf(Math.min(usedEL, broughtForward));
		double usedFromCurrent = LeaveDayCalc.roundHalf(Math.max(0, usedEL - usedFromCarry));
		double carryRemaining = LeaveDayCalc.roundHalf(Math.max(0, broughtForward - usedFromCarry));
		double currentRemaining = LeaveDayCalc.roundHalf(Math.max(0, currentYearEarned - usedFromCurrent));
		double elAvailable = LeaveDayCalc.roundHalf(carryRemaining + currentRemaining);

		double clStarting = opening.clAvailable();
		double clAvailable = LeaveDayCalc.roundHalf(Math.max(0, clStarting - usedCL));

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
				slUsed = LeaveDayCalc.roundHalf(slUsed + days);
				slBalance = LeaveDayCalc.roundHalf(slBalance - days);
			}
		}

		LocalDate slCursor = slAsOfDate.plusMonths(1).withDayOfMonth(1);
		while (slCursor.getYear() == year && !slCursor.isAfter(asOf)) {
			if (slBalance < slMax - 1e-9) {
				double credit = Math.min(slAccrual, LeaveDayCalc.roundHalf(slMax - slBalance));
				slBalance = LeaveDayCalc.roundHalf(slBalance + credit);
				slEarned = LeaveDayCalc.roundHalf(slEarned + credit);
			}
			String monthPrefix = YearMonth.from(slCursor).toString();
			for (ActualLeaveDto leave : slLeaves) {
				if (leave.date().startsWith(monthPrefix) && leave.date().compareTo(untilISO) <= 0) {
					double days = leave.halfDay() ? 0.5 : 1;
					slUsed = LeaveDayCalc.roundHalf(slUsed + days);
					slBalance = LeaveDayCalc.roundHalf(slBalance - days);
				}
			}
			slCursor = slCursor.plusMonths(1).withDayOfMonth(1);
		}

		double slAvailable = LeaveDayCalc.roundHalf(Math.max(0, Math.min(slMax, slBalance)));
		double slEarnedReported = LeaveDayCalc.roundHalf(Math.min(slMax, slEarned));
		double slTakenYtd = LeaveDayCalc.roundHalf(data.actualLeaves().stream()
				.filter(l -> "SL".equals(l.type()) && l.date() != null && l.date().startsWith(String.valueOf(year)))
				.mapToDouble(l -> l.halfDay() ? 0.5 : 1)
				.sum());

		double totalEarned = LeaveDayCalc.roundHalf(clStarting + totalEarnedEL + slEarnedReported);
		double totalUsed = LeaveDayCalc.roundHalf(usedCL + usedEL + slUsed);
		double totalAvailable = LeaveDayCalc.roundHalf(clAvailable + elAvailable + slAvailable);
		double utilization = totalEarned > 0 ? LeaveDayCalc.roundHalf((totalUsed / totalEarned) * 100) : 0;

		return new LeaveBalancesDto(
				asOf.toString(),
				asOfISO,
				monthsAfter,
				accruedEL,
				new LeaveBalancesDto.Cl(clStarting, usedCL, clAvailable),
				new LeaveBalancesDto.El(
						LeaveDayCalc.roundHalf(broughtForward), currentYearEarned, opening.elYear(), accruedEL, totalEarnedEL,
						usedEL, usedFromCarry, usedFromCurrent, carryRemaining, currentRemaining, elAvailable, carryEnabled),
				new LeaveBalancesDto.Sl(
						slEarnedReported, slUsed, slTakenYtd, slAvailable, slMax, slAvailable >= slMax - 1e-9,
						opening.slAvailable(), slAsOfISO),
				new LeaveBalancesDto.Total(totalAvailable, totalUsed, totalEarned, utilization));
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
}

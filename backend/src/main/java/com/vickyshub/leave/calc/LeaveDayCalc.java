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
public class LeaveDayCalc {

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
}

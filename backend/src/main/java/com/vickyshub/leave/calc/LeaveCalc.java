package com.vickyshub.leave.calc;

import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveForecastPointDto;
import com.vickyshub.leave.dashboard.LeavePlanningSnapshotDto;
import com.vickyshub.leave.dashboard.LeaveRangeAnalysisDto;
import com.vickyshub.leave.dashboard.LeaveTakenDto;
import com.vickyshub.leave.dashboard.LeaveValidationDto;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class LeaveCalc {

	private final LeaveDayCalc days;
	private final LeaveBalanceCalc balances;
	private final LeaveForecastCalc forecast;
	private final LeaveValidationCalc validation;

	public LeaveCalc(LeaveDayCalc days, LeaveBalanceCalc balances, LeaveForecastCalc forecast, LeaveValidationCalc validation) {
		this.days = days;
		this.balances = balances;
		this.forecast = forecast;
		this.validation = validation;
	}

	public static double roundHalf(double n) {
		return LeaveDayCalc.roundHalf(n);
	}

	public boolean isWeekend(LocalDate date, List<Integer> weekends) {
		return days.isWeekend(date, weekends);
	}

	public boolean isHoliday(String iso, List<HolidayDto> holidays) {
		return days.isHoliday(iso, holidays);
	}

	public boolean isNonWorkingDay(String iso, LeaveDocumentDto data) {
		return days.isNonWorkingDay(iso, data);
	}

	public boolean isActivePlan(PlannedLeaveDto plan) {
		return days.isActivePlan(plan);
	}

	public LeaveRangeAnalysisDto analyzeDateRange(String startISO, String endISO, LeaveDocumentDto data, boolean halfDay) {
		return days.analyzeDateRange(startISO, endISO, data, halfDay);
	}

	public int monthsAccruedAfter(LocalDate asOfDate, LocalDate untilDate, int year) {
		return days.monthsAccruedAfter(asOfDate, untilDate, year);
	}

	public LeaveTakenDto takenByType(LeaveDocumentDto data, int year) {
		return balances.takenByType(data, year);
	}

	public LeaveBalancesDto balances(LeaveDocumentDto data, LocalDate asOf, String excludeActualId) {
		return balances.balances(data, asOf, excludeActualId);
	}

	public LeavePlanningSnapshotDto planningSnapshot(LeaveDocumentDto data, LocalDate today) {
		return forecast.planningSnapshot(data, today);
	}

	public List<LeaveForecastPointDto> forecast(LeaveDocumentDto data, int monthsAhead, LocalDate asOf) {
		return forecast.forecast(data, monthsAhead, asOf);
	}

	public double yearEndElCarry(LeaveDocumentDto data, int fromYear) {
		return balances.yearEndElCarry(data, fromYear);
	}

	public LeaveValidationDto validateActual(LeaveDocumentDto data, String id, String date, String type, boolean halfDay) {
		return validation.validateActual(data, id, date, type, halfDay);
	}

	public LeaveValidationDto validatePlanned(
			LeaveDocumentDto data, String id, String startDate, String endDate, String type, String status, boolean halfDay) {
		return validation.validatePlanned(data, id, startDate, endDate, type, status, halfDay);
	}
}

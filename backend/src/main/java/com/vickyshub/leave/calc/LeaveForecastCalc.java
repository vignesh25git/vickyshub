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
public class LeaveForecastCalc {
	private final LeaveDayCalc days;
	private final LeaveBalanceCalc balanceCalc;

	public LeaveForecastCalc(
			LeaveDayCalc days,
			LeaveBalanceCalc balanceCalc) {
		this.days = days;
		this.balanceCalc = balanceCalc;
	}

	public LeavePlanningSnapshotDto planningSnapshot(LeaveDocumentDto data, LocalDate today) {
		String start = YearMonth.from(today) + "-01";
		LeaveBalancesDto balances = balanceCalc.balances(data, today, null);
		int planCount = 0;
		double plannedDays = 0;
		double plannedEL = 0;
		double plannedCL = 0;
		double plannedSL = 0;
		for (PlannedLeaveDto plan : data.plannedLeaves()) {
			if (!days.isActivePlan(plan) || plan.endDate() == null || plan.endDate().compareTo(start) < 0) {
				continue;
			}
			LeaveRangeAnalysisDto analysis = days.analyzeDateRange(plan.startDate(), plan.endDate(), data, plan.halfDay());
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
			plannedDays = LeaveDayCalc.roundHalf(plannedDays + days);
			if ("EL".equals(plan.type())) {
				plannedEL = LeaveDayCalc.roundHalf(plannedEL + days);
			}
			if ("CL".equals(plan.type())) {
				plannedCL = LeaveDayCalc.roundHalf(plannedCL + days);
			}
			if ("SL".equals(plan.type())) {
				plannedSL = LeaveDayCalc.roundHalf(plannedSL + days);
			}
		}
		double carryNow = balances.EL().carryRemaining();
		double currentNow = balances.EL().currentRemaining();
		double fromCarry = LeaveDayCalc.roundHalf(Math.min(plannedEL, carryNow));
		double fromCurrent = LeaveDayCalc.roundHalf(Math.max(0, plannedEL - fromCarry));
		double carryAfter = LeaveDayCalc.roundHalf(Math.max(0, carryNow - fromCarry));
		double currentAfter = LeaveDayCalc.roundHalf(Math.max(0, currentNow - fromCurrent));
		return new LeavePlanningSnapshotDto(
				start, planCount, plannedDays, plannedEL, plannedCL, plannedSL,
				carryNow, carryAfter, currentAfter, balances.EL().available(), LeaveDayCalc.roundHalf(carryAfter + currentAfter));
	}

	public List<LeaveForecastPointDto> forecast(LeaveDocumentDto data, int monthsAhead, LocalDate asOf) {
		List<LeaveForecastPointDto> points = new ArrayList<>();
		LocalDate start = asOf.withDayOfMonth(1);
		for (int i = 0; i <= monthsAhead; i++) {
			LocalDate pointDate = start.plusMonths(i);
			LocalDate asOfPoint = i == 0 ? asOf : pointDate.withDayOfMonth(pointDate.lengthOfMonth());
			LeaveBalancesDto balances = balanceCalc.balances(data, asOfPoint, null);
			double elAvail = balances.EL().available();
			double clAvail = balances.CL().available();
			double slAvail = balances.SL().available();
			for (PlannedLeaveDto plan : data.plannedLeaves()) {
				if (!days.isActivePlan(plan) || plan.startDate().compareTo(asOfPoint.toString()) > 0) {
					continue;
				}
				LeaveRangeAnalysisDto analysis = days.analyzeDateRange(plan.startDate(), plan.endDate(), data, plan.halfDay());
				if ("CL".equals(plan.type())) {
					clAvail = LeaveDayCalc.roundHalf(clAvail - analysis.working());
				}
				if ("EL".equals(plan.type())) {
					elAvail = LeaveDayCalc.roundHalf(elAvail - analysis.working());
				}
				if ("SL".equals(plan.type())) {
					slAvail = LeaveDayCalc.roundHalf(slAvail - analysis.working());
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
					Math.max(0, LeaveDayCalc.roundHalf(clAvail + elAvail + slAvail)),
					balances.EL().earned(),
					balances.SL().earned()));
		}
		return points;
	}
}

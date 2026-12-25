package com.vickyshub.leave.report;

import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveStore;
import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveForecastPointDto;
import com.vickyshub.leave.dashboard.LeaveRangeAnalysisDto;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class LeaveReportBoardService {

	private final LeaveStore store;
	private final LeaveCalc calc;
	private final LeaveDashboardReports reports;

	public LeaveReportBoardService(LeaveStore store, LeaveCalc calc, LeaveDashboardReports reports) {
		this.store = store;
		this.calc = calc;
		this.reports = reports;
	}

	public LeaveReportBoardDto board(String username, Integer year) {
		LeaveDocumentDto data = store.document(username);
		int reportYear = year == null ? data.settings().year() : year;
		LeaveReportsDto base = reports.reports(username, reportYear);
		List<Double> plannedByMonth = zeros();
		List<Double> actualByMonth = zeros();
		fillPlannedActual(data, reportYear, plannedByMonth, actualByMonth);
		return new LeaveReportBoardDto(
				reportYear,
				base.balances(),
				base.monthly(),
				plannedByMonth,
				actualByMonth,
				monthEndTrend(data, reportYear),
				calc.forecast(data, 8, store.today()),
				yearly(data, reportYear, base.balances()),
				usage(base.balances()),
				plannedVsActual(data, reportYear),
				holidays(data, reportYear));
	}

	private List<Double> zeros() {
		List<Double> values = new ArrayList<>();
		for (int i = 0; i < 12; i++) {
			values.add(0.0);
		}
		return values;
	}

	private void fillPlannedActual(LeaveDocumentDto data, int year, List<Double> planned, List<Double> actual) {
		String prefix = String.valueOf(year);
		for (PlannedLeaveDto plan : data.plannedLeaves()) {
			if (List.of("Cancelled", "Not Taken").contains(plan.status() == null ? "" : plan.status())) {
				continue;
			}
			LeaveRangeAnalysisDto analysis = calc.analyzeDateRange(plan.startDate(), plan.endDate(), data, plan.halfDay());
			if (plan.halfDay() && analysis.chargeable() == 0.5 && plan.startDate().startsWith(prefix)) {
				int month = Integer.parseInt(plan.startDate().substring(5, 7)) - 1;
				planned.set(month, LeaveCalc.roundHalf(planned.get(month) + 0.5));
				continue;
			}
			for (String iso : analysis.workingDates()) {
				if (!iso.startsWith(prefix)) {
					continue;
				}
				int month = Integer.parseInt(iso.substring(5, 7)) - 1;
				planned.set(month, LeaveCalc.roundHalf(planned.get(month) + 1));
			}
		}
		for (ActualLeaveDto leave : data.actualLeaves()) {
			if (leave.date() == null || !leave.date().startsWith(prefix)) {
				continue;
			}
			int month = Integer.parseInt(leave.date().substring(5, 7)) - 1;
			actual.set(month, LeaveCalc.roundHalf(actual.get(month) + (leave.halfDay() ? 0.5 : 1)));
		}
	}

	private List<LeaveForecastPointDto> monthEndTrend(LeaveDocumentDto data, int year) {
		List<LeaveForecastPointDto> points = new ArrayList<>();
		for (int month = 1; month <= 12; month++) {
			LocalDate asOf = YearMonth.of(year, month).atEndOfMonth();
			LeaveBalancesDto bal = calc.balances(data, asOf, null);
			points.add(new LeaveForecastPointDto(
					asOf.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
					year,
					month,
					bal.CL().available(),
					bal.EL().available(),
					bal.SL().available(),
					bal.total().available(),
					bal.EL().earned(),
					bal.SL().earned()));
		}
		return points;
	}

	private LeaveReportBoardDto.Yearly yearly(LeaveDocumentDto data, int year, LeaveBalancesDto balances) {
		int plans = (int) data.plannedLeaves().stream()
				.filter(calc::isActivePlan)
				.filter(p -> p.startDate().startsWith(String.valueOf(year)))
				.count();
		int holidays = (int) data.holidays().stream().filter(h -> h.date().startsWith(String.valueOf(year))).count();
		return new LeaveReportBoardDto.Yearly(plans, holidays, balances.monthsAccrued());
	}

	private List<LeaveReportBoardDto.UsageRow> usage(LeaveBalancesDto bal) {
		double total = bal.total().used() == 0 ? 1 : bal.total().used();
		return List.of(
				new LeaveReportBoardDto.UsageRow("CL", bal.CL().used(), bal.CL().available(), bal.CL().total(),
						(int) Math.round((bal.CL().used() / total) * 100)),
				new LeaveReportBoardDto.UsageRow("EL", bal.EL().used(), bal.EL().available(), bal.EL().earned(),
						(int) Math.round((bal.EL().used() / total) * 100)),
				new LeaveReportBoardDto.UsageRow("SL", bal.SL().used(), bal.SL().available(), bal.SL().earned(),
						(int) Math.round((bal.SL().used() / total) * 100)));
	}

	private LeaveReportBoardDto.PlannedVsActual plannedVsActual(LeaveDocumentDto data, int year) {
		String prefix = String.valueOf(year);
		double plannedWorking = 0;
		double plannedCancelled = 0;
		int matched = 0;
		for (PlannedLeaveDto plan : data.plannedLeaves()) {
			if (!plan.startDate().startsWith(prefix) && !plan.endDate().startsWith(prefix)) {
				continue;
			}
			LeaveRangeAnalysisDto analysis = calc.analyzeDateRange(plan.startDate(), plan.endDate(), data, plan.halfDay());
			if ("Cancelled".equals(plan.status())) {
				plannedCancelled += analysis.working();
			} else {
				plannedWorking += analysis.working();
			}
			if (calc.isActivePlan(plan)) {
				LocalDate cursor = LocalDate.parse(plan.startDate());
				LocalDate end = LocalDate.parse(plan.endDate());
				while (!cursor.isAfter(end)) {
					String iso = cursor.toString();
					if (data.actualLeaves().stream().anyMatch(l -> iso.equals(l.date()))) {
						matched += 1;
					}
					cursor = cursor.plusDays(1);
				}
			}
		}
		double actual = data.actualLeaves().stream()
				.filter(l -> l.date() != null && l.date().startsWith(prefix))
				.mapToDouble(l -> l.halfDay() ? 0.5 : 1)
				.sum();
		return new LeaveReportBoardDto.PlannedVsActual(
				LeaveCalc.roundHalf(plannedWorking),
				LeaveCalc.roundHalf(plannedCancelled),
				LeaveCalc.roundHalf(actual),
				matched,
				LeaveCalc.roundHalf(actual - plannedWorking));
	}

	private LeaveReportBoardDto.HolidaySummary holidays(LeaveDocumentDto data, int year) {
		List<HolidayDto> holidays = data.holidays().stream()
				.filter(h -> h.date().startsWith(String.valueOf(year)))
				.sorted(Comparator.comparing(HolidayDto::date))
				.toList();
		Map<String, Integer> byType = new LinkedHashMap<>();
		holidays.forEach(h -> byType.merge(h.type(), 1, Integer::sum));
		return new LeaveReportBoardDto.HolidaySummary(holidays.size(), byType, holidays);
	}
}

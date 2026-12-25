package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveStore;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class LeaveOverviewService {

	private final LeaveStore store;
	private final LeaveCalc calc;

	public LeaveOverviewService(LeaveStore store, LeaveCalc calc) {
		this.store = store;
		this.calc = calc;
	}

	public LeaveOverviewDto overview(String username) {
		LeaveDocumentDto data = store.document(username);
		LocalDate today = store.today();
		String iso = today.toString();
		String status = calc.isHoliday(iso, data.holidays()) ? "Holiday"
				: calc.isWeekend(today, data.settings().weekends()) ? "Weekend"
				: data.actualLeaves().stream().anyMatch(l -> iso.equals(l.date())) ? "On leave"
				: "Working day";
		return new LeaveOverviewDto(
				iso,
				status,
				calc.balances(data, today, null),
				calc.planningSnapshot(data, today),
				calc.takenByType(data, data.settings().year()),
				week(data, today, 0),
				week(data, today, 1),
				month(data, today),
				countdown(data, today),
				upcomingPlans(data, iso),
				upcomingHolidays(data, today),
				data.empty());
	}

	private LeaveOverviewDto.WeekSummary week(LeaveDocumentDto data, LocalDate today, int offset) {
		LocalDate monday = today.with(DayOfWeek.MONDAY).plusWeeks(offset);
		LocalDate sunday = monday.plusDays(6);
		String start = monday.toString();
		String end = sunday.toString();
		List<LeaveOverviewDto.WeekPlan> plans = new ArrayList<>();
		data.plannedLeaves().stream()
				.filter(p -> !List.of("Cancelled", "Not Taken").contains(p.status() == null ? "" : p.status()))
				.filter(p -> p.startDate().compareTo(end) <= 0 && p.endDate().compareTo(start) >= 0)
				.sorted(Comparator.comparing(PlannedLeaveDto::startDate))
				.forEach(p -> {
					var analysis = calc.analyzeDateRange(p.startDate(), p.endDate(), data, p.halfDay());
					long inWeek = analysis.workingDates().stream().filter(d -> d.compareTo(start) >= 0 && d.compareTo(end) <= 0).count();
					double days = p.halfDay() && analysis.chargeable() == 0.5 ? 0.5 : (inWeek == 0 ? analysis.working() : inWeek);
					plans.add(new LeaveOverviewDto.WeekPlan(p, days));
				});
		List<HolidayDto> holidays = data.holidays().stream()
				.filter(h -> h.date().compareTo(start) >= 0 && h.date().compareTo(end) <= 0)
				.sorted(Comparator.comparing(HolidayDto::date))
				.toList();
		return new LeaveOverviewDto.WeekSummary(start, end, plans, holidays);
	}

	private LeaveOverviewDto.MonthSummary month(LeaveDocumentDto data, LocalDate today) {
		String prefix = today.toString().substring(0, 7);
		double cl = 0;
		double el = 0;
		double sl = 0;
		for (ActualLeaveDto leave : data.actualLeaves()) {
			if (leave.date() == null || !leave.date().startsWith(prefix)) {
				continue;
			}
			double days = leave.halfDay() ? 0.5 : 1;
			if ("CL".equals(leave.type())) {
				cl = LeaveCalc.roundHalf(cl + days);
			} else if ("EL".equals(leave.type())) {
				el = LeaveCalc.roundHalf(el + days);
			} else if ("SL".equals(leave.type())) {
				sl = LeaveCalc.roundHalf(sl + days);
			}
		}
		int planned = (int) data.plannedLeaves().stream()
				.filter(calc::isActivePlan)
				.filter(p -> p.startDate().startsWith(prefix))
				.count();
		int holidays = (int) data.holidays().stream().filter(h -> h.date().startsWith(prefix)).count();
		double used = LeaveCalc.roundHalf(cl + el + sl);
		String name = today.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + today.getYear();
		boolean empty = used == 0 && planned == 0 && holidays == 0;
		return new LeaveOverviewDto.MonthSummary(name, used, cl, el, sl, planned, holidays, empty);
	}

	private LeaveOverviewDto.HolidayCountdown countdown(LeaveDocumentDto data, LocalDate today) {
		return data.holidays().stream()
				.filter(h -> h.date().compareTo(today.toString()) >= 0)
				.min(Comparator.comparing(HolidayDto::date))
				.map(h -> new LeaveOverviewDto.HolidayCountdown(h, (int) (LocalDate.parse(h.date()).toEpochDay() - today.toEpochDay())))
				.orElse(new LeaveOverviewDto.HolidayCountdown(null, 0));
	}

	private List<LeaveOverviewDto.UpcomingPlan> upcomingPlans(LeaveDocumentDto data, String today) {
		return data.plannedLeaves().stream()
				.filter(calc::isActivePlan)
				.filter(p -> p.endDate().compareTo(today) >= 0)
				.sorted(Comparator.comparing(PlannedLeaveDto::startDate))
				.limit(5)
				.map(p -> new LeaveOverviewDto.UpcomingPlan(p, calc.analyzeDateRange(p.startDate(), p.endDate(), data, p.halfDay()).working()))
				.toList();
	}

	private List<LeaveOverviewDto.UpcomingHoliday> upcomingHolidays(LeaveDocumentDto data, LocalDate today) {
		return data.holidays().stream()
				.filter(h -> h.date().compareTo(today.toString()) >= 0)
				.sorted(Comparator.comparing(HolidayDto::date))
				.limit(5)
				.map(h -> new LeaveOverviewDto.UpcomingHoliday(h, (int) (LocalDate.parse(h.date()).toEpochDay() - today.toEpochDay())))
				.toList();
	}
}

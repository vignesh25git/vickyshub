package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveStore;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class LeaveCalendarService {

	private final LeaveStore store;
	private final LeaveCalc calc;

	public LeaveCalendarService(LeaveStore store, LeaveCalc calc) {
		this.store = store;
		this.calc = calc;
	}

	public LeaveCalendarDto calendar(String username, Integer year) {
		LeaveDocumentDto data = store.document(username);
		int calendarYear = year == null ? data.settings().year() : year;
		Map<String, HolidayDto> holidays = new HashMap<>();
		data.holidays().forEach(h -> {
			if (h.date() != null && h.date().startsWith(String.valueOf(calendarYear))) {
				holidays.put(h.date(), h);
			}
		});
		Map<String, ActualLeaveDto> actuals = new HashMap<>();
		data.actualLeaves().forEach(l -> {
			if (l.date() != null && l.date().startsWith(String.valueOf(calendarYear))) {
				actuals.put(l.date(), l);
			}
		});
		Map<String, PlannedLeaveDto> planned = plannedByDate(data, calendarYear);
		Set<String> longWeekends = longWeekends(data, holidays, calendarYear);
		Set<String> bridges = bridges(data, holidays, calendarYear);
		List<LeaveCalendarDto.Month> months = new ArrayList<>();
		for (int month = 1; month <= 12; month++) {
			YearMonth ym = YearMonth.of(calendarYear, month);
			List<LeaveCalendarDto.Day> days = new ArrayList<>();
			for (int day = 1; day <= ym.lengthOfMonth(); day++) {
				LocalDate date = ym.atDay(day);
				String iso = date.toString();
				HolidayDto holiday = holidays.get(iso);
				PlannedLeaveDto plan = planned.get(iso);
				ActualLeaveDto actual = actuals.get(iso);
				days.add(new LeaveCalendarDto.Day(
						iso,
						day,
						calc.isWeekend(date, data.settings().weekends()),
						holiday != null,
						holiday == null ? "" : holiday.name(),
						holiday,
						plan != null,
						plan,
						actual != null,
						actual,
						bridges.contains(iso) || longWeekends.contains(iso),
						longWeekends.contains(iso),
						data.dayNotes().getOrDefault(iso, "")));
			}
			months.add(new LeaveCalendarDto.Month(
					month,
					ym.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH),
					ym.atDay(1).getDayOfWeek().getValue() % 7,
					ym.lengthOfMonth(),
					days));
		}
		return new LeaveCalendarDto(calendarYear, months);
	}

	private Map<String, PlannedLeaveDto> plannedByDate(LeaveDocumentDto data, int year) {
		Map<String, PlannedLeaveDto> planned = new HashMap<>();
		String start = year + "-01-01";
		String end = year + "-12-31";
		for (PlannedLeaveDto plan : data.plannedLeaves()) {
			if (!calc.isActivePlan(plan) || plan.endDate().compareTo(start) < 0 || plan.startDate().compareTo(end) > 0) {
				continue;
			}
			LocalDate cursor = LocalDate.parse(plan.startDate());
			LocalDate last = LocalDate.parse(plan.endDate());
			while (!cursor.isAfter(last)) {
				String iso = cursor.toString();
				if (iso.startsWith(String.valueOf(year)) && !planned.containsKey(iso)) {
					planned.put(iso, plan);
				}
				cursor = cursor.plusDays(1);
			}
		}
		return planned;
	}

	private Set<String> longWeekends(LeaveDocumentDto data, Map<String, HolidayDto> holidays, int year) {
		Set<String> marked = new HashSet<>();
		List<String> streak = new ArrayList<>();
		for (int month = 1; month <= 12; month++) {
			YearMonth ym = YearMonth.of(year, month);
			for (int day = 1; day <= ym.lengthOfMonth(); day++) {
				LocalDate date = ym.atDay(day);
				String iso = date.toString();
				boolean nonWorking = calc.isWeekend(date, data.settings().weekends()) || holidays.containsKey(iso);
				if (nonWorking) {
					streak.add(iso);
				} else {
					if (streak.size() >= 3) {
						marked.addAll(streak);
					}
					streak.clear();
				}
			}
		}
		if (streak.size() >= 3) {
			marked.addAll(streak);
		}
		return marked;
	}

	private Set<String> bridges(LeaveDocumentDto data, Map<String, HolidayDto> holidays, int year) {
		Set<String> bridges = new HashSet<>();
		for (String holiday : holidays.keySet()) {
			LocalDate date = LocalDate.parse(holiday);
			for (int offset : new int[] {-1, 1}) {
				LocalDate adj = date.plusDays(offset);
				if (adj.getYear() != year) {
					continue;
				}
				String iso = adj.toString();
				if (!calc.isWeekend(adj, data.settings().weekends()) && !holidays.containsKey(iso)) {
					bridges.add(iso);
				}
			}
		}
		return bridges;
	}
}

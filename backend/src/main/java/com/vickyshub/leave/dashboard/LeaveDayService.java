package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveStore;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LeaveDayService {

	private final LeaveStore store;
	private final LeaveCalc calc;
	private final LeaveCalendarService calendar;

	public LeaveDayService(LeaveStore store, LeaveCalc calc, LeaveCalendarService calendar) {
		this.store = store;
		this.calc = calc;
		this.calendar = calendar;
	}

	public LeaveDayDto day(String username, String date) {
		LocalDate parsed = LocalDate.parse(date);
		LeaveCalendarDto board = calendar.calendar(username, parsed.getYear());
		LeaveCalendarDto.Day found = board.months().get(parsed.getMonthValue() - 1).days().get(parsed.getDayOfMonth() - 1);
		List<String> bits = new ArrayList<>();
		if (found.holiday()) {
			bits.add("Holiday: " + found.holidayName());
		}
		if (found.weekend()) {
			bits.add("Weekend");
		}
		if (found.actual()) {
			String reason = found.actualRecord().reason() == null || found.actualRecord().reason().isBlank()
					? ""
					: " — " + found.actualRecord().reason();
			bits.add("Actual leave: " + found.actualRecord().type() + (found.actualRecord().halfDay() ? " (half day)" : "") + reason);
		}
		if (found.planned()) {
			bits.add("Planned: " + found.plannedRecord().type() + " (" + found.plannedRecord().status() + ")");
		}
		if (bits.isEmpty()) {
			bits.add("Working day");
		}
		return new LeaveDayDto(
				date,
				found.weekend(),
				found.holiday(),
				found.holidayName(),
				found.holidayRecord(),
				found.actualRecord(),
				found.plannedRecord(),
				found.notes(),
				String.join(" · ", bits),
				found.actual() || found.planned() || found.holiday());
	}

	public double yearEndElCarry(String username, int year) {
		return calc.yearEndElCarry(store.document(username), year);
	}
}

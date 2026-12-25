package com.vickyshub.leave.actual;

import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveStore;
import com.vickyshub.leave.document.LeaveDocumentDto;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LeaveActualBoardService {

	private final LeaveStore store;

	public LeaveActualBoardService(LeaveStore store) {
		this.store = store;
	}

	public LeaveActualBoardDto board(String username, String type, String search) {
		LeaveDocumentDto data = store.document(username);
		String typeFilter = type == null || type.isBlank() ? "all" : type;
		String query = search == null ? "" : search.trim().toLowerCase();
		List<LeaveActualBoardDto.Row> rows = new ArrayList<>();
		double days = 0;
		double cl = 0;
		double el = 0;
		double sl = 0;
		List<ActualLeaveDto> source = data.actualLeaves().stream()
				.sorted(Comparator.comparing(ActualLeaveDto::date, Comparator.nullsLast(Comparator.reverseOrder())))
				.toList();
		for (ActualLeaveDto leave : source) {
			if (!"all".equals(typeFilter) && !typeFilter.equals(leave.type())) {
				continue;
			}
			String hay = ((leave.reason() == null ? "" : leave.reason()) + " " + leave.type() + " " + (leave.date() == null ? "" : leave.date()))
					.toLowerCase();
			if (!query.isEmpty() && !hay.contains(query)) {
				continue;
			}
			double value = leave.halfDay() ? 0.5 : 1;
			days = LeaveCalc.roundHalf(days + value);
			if ("CL".equals(leave.type())) {
				cl = LeaveCalc.roundHalf(cl + value);
			} else if ("EL".equals(leave.type())) {
				el = LeaveCalc.roundHalf(el + value);
			} else if ("SL".equals(leave.type())) {
				sl = LeaveCalc.roundHalf(sl + value);
			}
			rows.add(new LeaveActualBoardDto.Row(leave, value));
		}
		return new LeaveActualBoardDto(rows, rows.size(), days, cl, el, sl);
	}
}

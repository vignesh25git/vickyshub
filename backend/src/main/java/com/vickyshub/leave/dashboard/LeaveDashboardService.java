package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveStore;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.report.LeaveReportsDto;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LeaveDashboardService {

	private final LeaveStore store;
	private final LeaveCalc calc;

	public LeaveDashboardService(LeaveStore store, LeaveCalc calc) {
		this.store = store;
		this.calc = calc;
	}

	public LeaveDocumentDto document(String username) {
		return store.document(username);
	}

	public LeaveDashboardDto dashboard(String username) {
		LeaveDocumentDto document = store.document(username);
		LocalDate today = store.today();
		return new LeaveDashboardDto(
				document,
				calc.balances(document, today, null),
				calc.planningSnapshot(document, today),
				calc.takenByType(document, document.settings().year()),
				calc.forecast(document, 8, today),
				calc.yearEndElCarry(document, document.settings().year()),
				document.empty());
	}

	public LeaveBalancesDto balances(String username) {
		return calc.balances(store.document(username), store.today(), null);
	}

	public LeaveReportsDto reports(String username, Integer year) {
		LeaveDocumentDto document = store.document(username);
		int reportYear = year == null ? document.settings().year() : year;
		List<LeaveReportsDto.MonthUsage> monthly = new ArrayList<>();
		for (int month = 1; month <= 12; month++) {
			String prefix = reportYear + "-" + String.format("%02d", month);
			double cl = 0;
			double el = 0;
			double sl = 0;
			for (ActualLeaveDto leave : document.actualLeaves()) {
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
			monthly.add(new LeaveReportsDto.MonthUsage(month, cl, el, sl));
		}
		LocalDate today = store.today();
		return new LeaveReportsDto(
				reportYear,
				calc.balances(document, today, null),
				monthly,
				calc.forecast(document, 5, today),
				calc.forecast(document, 8, today));
	}
}

package com.vickyshub.leave.planned;

import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveStore;
import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveRangeAnalysisDto;
import com.vickyshub.leave.document.LeaveDocumentDto;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LeavePlanningBoardService {

	private final LeaveStore store;
	private final LeaveCalc calc;

	public LeavePlanningBoardService(LeaveStore store, LeaveCalc calc) {
		this.store = store;
		this.calc = calc;
	}

	public LeavePlanningBoardDto board(String username, String status, String type, String search) {
		LeaveDocumentDto data = store.document(username);
		List<LeavePlanningBoardDto.Row> rows = new ArrayList<>();
		double working = 0;
		double cl = 0;
		double el = 0;
		double sl = 0;
		String statusFilter = status == null || status.isBlank() ? "all" : status;
		String typeFilter = type == null || type.isBlank() ? "all" : type;
		String query = search == null ? "" : search.trim().toLowerCase();
		for (PlannedLeaveDto plan : data.plannedLeaves()) {
			String planStatus = plan.status() == null ? "Planned" : plan.status();
			if (!"all".equals(statusFilter) && !planStatus.equals(statusFilter)) {
				continue;
			}
			if (!"all".equals(typeFilter) && !typeFilter.equals(plan.type())) {
				continue;
			}
			String hay = ((plan.reason() == null ? "" : plan.reason()) + " " + plan.type() + " " + planStatus).toLowerCase();
			if (!query.isEmpty() && !hay.contains(query)) {
				continue;
			}
			LeaveRangeAnalysisDto analysis = calc.analyzeDateRange(plan.startDate(), plan.endDate(), data, plan.halfDay());
			if (!"Cancelled".equals(planStatus)) {
				working = LeaveCalc.roundHalf(working + analysis.chargeable());
				if ("CL".equals(plan.type())) {
					cl = LeaveCalc.roundHalf(cl + analysis.chargeable());
				} else if ("EL".equals(plan.type())) {
					el = LeaveCalc.roundHalf(el + analysis.chargeable());
				} else if ("SL".equals(plan.type())) {
					sl = LeaveCalc.roundHalf(sl + analysis.chargeable());
				}
			}
			rows.add(new LeavePlanningBoardDto.Row(
					plan,
					analysis.total(),
					analysis.working(),
					analysis.holidayOverlap(),
					analysis.weekendOverlap(),
					balanceCell(data, plan, analysis, planStatus),
					!"Cancelled".equals(planStatus) && !"Taken".equals(planStatus),
					!"Cancelled".equals(planStatus) && "Taken".equals(planStatus)));
		}
		return new LeavePlanningBoardDto(
				calc.planningSnapshot(data, store.today()),
				rows,
				rows.size(),
				working,
				cl,
				el,
				sl);
	}

	private String balanceCell(LeaveDocumentDto data, PlannedLeaveDto plan, LeaveRangeAnalysisDto analysis, String status) {
		LeaveBalancesDto balances = calc.balances(data, LocalDate.parse(plan.endDate()), null);
		double available = switch (plan.type()) {
			case "CL" -> balances.CL().available();
			case "EL" -> balances.EL().available();
			case "SL" -> balances.SL().available();
			default -> 0;
		};
		if ("Taken".equals(status)) {
			return plan.type() + ": " + available;
		}
		if ("Cancelled".equals(status)) {
			return "—";
		}
		return plan.type() + ": " + LeaveCalc.roundHalf(available - analysis.chargeable());
	}
}

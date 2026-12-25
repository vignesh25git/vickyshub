package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveStore;
import com.vickyshub.leave.document.LeaveDocumentDto;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LeaveBalancesListService {

	private final LeaveStore store;
	private final LeaveCalc calc;

	public LeaveBalancesListService(LeaveStore store, LeaveCalc calc) {
		this.store = store;
		this.calc = calc;
	}

	public LeaveBalancesListDto list(String username) {
		LeaveDocumentDto data = store.document(username);
		LeaveBalancesDto balances = calc.balances(data, store.today(), null);
		int year = data.settings().year();
		String yearEnd = year + "-12-31";
		String nextYearEnd = (year + 1) + "-12-31";
		List<LeaveBalancesListDto.Row> rows = List.of(
				new LeaveBalancesListDto.Row(
						"Casual Leave (CL)",
						balances.CL().available(),
						yearEnd,
						"Starting " + balances.CL().total() + " − used since as-of " + balances.CL().used(),
						false),
				new LeaveBalancesListDto.Row(
						"Earned Leave — Carry Forward",
						balances.EL().carryRemaining(),
						yearEnd,
						"Entered carry " + balances.EL().broughtForward() + " − used from carry " + balances.EL().usedFromCarry(),
						false),
				new LeaveBalancesListDto.Row(
						"Earned Leave — Current Year",
						balances.EL().currentRemaining(),
						nextYearEnd,
						"Opening year " + balances.EL().openingYear() + " + accrued " + balances.EL().accrued()
								+ " − used from year " + balances.EL().usedFromCurrent(),
						false),
				new LeaveBalancesListDto.Row(
						"Earned Leave — Total Available",
						balances.EL().available(),
						"",
						"Carry remaining " + balances.EL().carryRemaining() + " + year remaining " + balances.EL().currentRemaining(),
						false),
				new LeaveBalancesListDto.Row(
						"Sick Leave (SL)",
						balances.SL().available(),
						"No expiry",
						"Office snapshot " + balances.SL().opening() + " as of " + balances.SL().asOf()
								+ " · used after as-of " + balances.SL().used() + " · max " + balances.SL().max(),
						false),
				new LeaveBalancesListDto.Row(
						"Total Available",
						balances.total().available(),
						"",
						"CL " + balances.CL().available() + " + EL " + balances.EL().available() + " + SL " + balances.SL().available(),
						true));
		String hint = "CL/EL use as-of " + balances.openingAsOf() + "; SL uses as-of " + balances.SL().asOf()
				+ ". Monthly accrual is automatic after each as-of date. Edit values in Settings.";
		return new LeaveBalancesListDto(year, balances.openingAsOf(), hint, rows);
	}
}

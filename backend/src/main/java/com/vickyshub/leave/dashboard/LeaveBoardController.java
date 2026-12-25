package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.actual.LeaveActualBoardDto;
import com.vickyshub.leave.actual.LeaveActualBoardService;
import com.vickyshub.leave.planned.LeavePlanningBoardDto;
import com.vickyshub.leave.planned.LeavePlanningBoardService;
import com.vickyshub.leave.report.LeaveReportBoardDto;
import com.vickyshub.leave.report.LeaveReportBoardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leave")
public class LeaveBoardController {

	private final LeaveOverviewService overview;
	private final LeaveCalendarService calendar;
	private final LeaveBalancesListService balances;
	private final LeavePlanningBoardService planning;
	private final LeaveActualBoardService actuals;
	private final LeaveReportBoardService reports;
	private final LeaveDayService days;

	public LeaveBoardController(
			LeaveOverviewService overview,
			LeaveCalendarService calendar,
			LeaveBalancesListService balances,
			LeavePlanningBoardService planning,
			LeaveActualBoardService actuals,
			LeaveReportBoardService reports,
			LeaveDayService days) {
		this.overview = overview;
		this.calendar = calendar;
		this.balances = balances;
		this.planning = planning;
		this.actuals = actuals;
		this.reports = reports;
		this.days = days;
	}

	@GetMapping("/overview")
	public LeaveOverviewDto overview(Authentication authentication) {
		return overview.overview(authentication.getName());
	}

	@GetMapping("/calendar")
	public LeaveCalendarDto calendar(Authentication authentication, @RequestParam(required = false) Integer year) {
		return calendar.calendar(authentication.getName(), year);
	}

	@GetMapping("/balances-list")
	public LeaveBalancesListDto balancesList(Authentication authentication) {
		return balances.list(authentication.getName());
	}

	@GetMapping("/planning-board")
	public LeavePlanningBoardDto planning(
			Authentication authentication,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) String type,
			@RequestParam(required = false) String search) {
		return planning.board(authentication.getName(), status, type, search);
	}

	@GetMapping("/actual-board")
	public LeaveActualBoardDto actual(
			Authentication authentication,
			@RequestParam(required = false) String type,
			@RequestParam(required = false) String search) {
		return actuals.board(authentication.getName(), type, search);
	}

	@GetMapping("/report-board")
	public LeaveReportBoardDto reports(Authentication authentication, @RequestParam(required = false) Integer year) {
		return reports.board(authentication.getName(), year);
	}

	@GetMapping("/day/{date}")
	public LeaveDayDto day(Authentication authentication, @PathVariable String date) {
		return days.day(authentication.getName(), date);
	}

	@GetMapping("/year-end-el")
	public double yearEndEl(Authentication authentication, @RequestParam int year) {
		return days.yearEndElCarry(authentication.getName(), year);
	}
}

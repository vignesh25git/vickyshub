package com.vickyshub.leave.dashboard;

import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.report.LeaveReportsDto;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leave")
public class LeaveDashboardController {

	private final LeaveDashboardService dashboard;

	public LeaveDashboardController(LeaveDashboardService dashboard) {
		this.dashboard = dashboard;
	}

	@GetMapping
	public LeaveDocumentDto document(Authentication authentication) {
		return dashboard.document(authentication.getName());
	}

	@GetMapping("/dashboard")
	public LeaveDashboardDto dashboard(Authentication authentication) {
		return dashboard.dashboard(authentication.getName());
	}

	@GetMapping("/balances")
	public LeaveBalancesDto balances(Authentication authentication) {
		return dashboard.balances(authentication.getName());
	}

	@GetMapping("/reports")
	public LeaveReportsDto reports(Authentication authentication, @RequestParam(required = false) Integer year) {
		return dashboard.reports(authentication.getName(), year);
	}

	@GetMapping("/export")
	public LeaveDocumentDto export(Authentication authentication) {
		return dashboard.document(authentication.getName());
	}
}

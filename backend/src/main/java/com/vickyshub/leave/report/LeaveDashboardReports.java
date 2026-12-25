package com.vickyshub.leave.report;

import com.vickyshub.leave.dashboard.LeaveDashboardService;
import org.springframework.stereotype.Service;

@Service
public class LeaveDashboardReports {

	private final LeaveDashboardService dashboard;

	public LeaveDashboardReports(LeaveDashboardService dashboard) {
		this.dashboard = dashboard;
	}

	public LeaveReportsDto reports(String username, Integer year) {
		return dashboard.reports(username, year);
	}
}

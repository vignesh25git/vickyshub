package com.vickyshub.health.dashboard;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.health.backup.HealthBackupRequest;
import com.vickyshub.health.backup.HealthBackupService;
import com.vickyshub.health.document.HealthDocumentDto;
import com.vickyshub.health.report.HealthReportBoardDto;
import com.vickyshub.health.report.HealthReportBoardService;

@RestController
@RequestMapping("/api/mothers-health")
public class HealthDashboardController {

	private final HealthDashboardService dashboard;
	private final HealthBackupService backups;
	private final HealthReportBoardService reports;

	public HealthDashboardController(
			HealthDashboardService dashboard,
			HealthBackupService backups,
			HealthReportBoardService reports) {
		this.dashboard = dashboard;
		this.backups = backups;
		this.reports = reports;
	}

	@GetMapping
	public HealthDocumentDto document(Authentication authentication) {
		return backups.export(authentication.getName());
	}

	@GetMapping("/dashboard")
	public HealthDashboardDto dashboard(Authentication authentication) {
		return dashboard.dashboard(authentication.getName());
	}

	@GetMapping("/overview")
	public HealthOverviewDto overview(Authentication authentication) {
		return dashboard.overview(authentication.getName());
	}

	@GetMapping("/reports")
	public HealthReportBoardDto reports(Authentication authentication) {
		return reports.board(authentication.getName());
	}

	@GetMapping("/export")
	public HealthDocumentDto export(Authentication authentication) {
		return backups.export(authentication.getName());
	}

	@PostMapping("/backup")
	public HealthDocumentDto backup(Authentication authentication, @RequestBody HealthBackupRequest request) {
		return backups.replaceAll(authentication.getName(), request);
	}
}

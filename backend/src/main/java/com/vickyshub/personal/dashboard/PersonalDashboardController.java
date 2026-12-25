package com.vickyshub.personal.dashboard;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.personal.backup.PersonalBackupService;
import com.vickyshub.personal.budget.BudgetViewDto;
import com.vickyshub.personal.document.PersonalDocumentDto;

@RestController
@RequestMapping("/api/personal")
public class PersonalDashboardController {

	private final PersonalDashboardService dashboard;
	private final PersonalBackupService backups;

	public PersonalDashboardController(PersonalDashboardService dashboard, PersonalBackupService backups) {
		this.dashboard = dashboard;
		this.backups = backups;
	}

	@GetMapping
	public PersonalDocumentDto document(Authentication authentication) {
		return backups.export(authentication.getName());
	}

	@GetMapping("/dashboard")
	public PersonalDashboardDto dashboard(Authentication authentication) {
		return dashboard.dashboard(authentication.getName());
	}

	@GetMapping("/budget")
	public BudgetViewDto budget(Authentication authentication, @RequestParam(required = false) String month) {
		return dashboard.budget(authentication.getName(), month);
	}

	@GetMapping("/graphs")
	public PersonalGraphsDto graphs(Authentication authentication, @RequestParam(required = false) String month) {
		return dashboard.graphs(authentication.getName(), month);
	}

	@GetMapping("/export")
	public PersonalDocumentDto export(Authentication authentication) {
		return backups.export(authentication.getName());
	}

	@PostMapping("/backup")
	public PersonalDocumentDto backup(Authentication authentication, @RequestBody PersonalDocumentDto body) {
		return backups.replaceFromBackup(authentication.getName(), body);
	}
}

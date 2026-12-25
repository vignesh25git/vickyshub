package com.vickyshub.tax.dashboard;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vickyshub.tax.backup.TaxBackupService;
import com.vickyshub.tax.common.TaxComputeDto;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.common.TaxStore;

@RestController
@RequestMapping("/api/tax")
public class TaxDashboardController {

	private final TaxStore store;
	private final TaxDashboardService dashboard;
	private final TaxBackupService backups;

	public TaxDashboardController(TaxStore store, TaxDashboardService dashboard, TaxBackupService backups) {
		this.store = store;
		this.dashboard = dashboard;
		this.backups = backups;
	}

	@GetMapping
	public TaxDocumentDto document(Authentication authentication) {
		return store.document(authentication.getName());
	}

	@GetMapping("/dashboard")
	public TaxDashboardDto dashboard(Authentication authentication) {
		return dashboard.dashboard(authentication.getName());
	}

	@GetMapping("/compute")
	public TaxComputeDto compute(Authentication authentication, @RequestParam(required = false) String fy) {
		return dashboard.compute(authentication.getName(), fy);
	}

	@GetMapping("/export")
	public TaxDocumentDto export(Authentication authentication) {
		return store.document(authentication.getName());
	}

	@PostMapping("/backup")
	public TaxDocumentDto backup(Authentication authentication, @RequestBody TaxDocumentDto body) {
		return backups.replaceFromBackup(authentication.getName(), body);
	}
}

package com.vickyshub.leave.backup;

import com.vickyshub.leave.document.LeaveDocumentDto;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leave")
public class LeaveBackupController {

	private final LeaveBackupService backups;

	public LeaveBackupController(LeaveBackupService backups) {
		this.backups = backups;
	}

	@PostMapping("/backup")
	public LeaveDocumentDto loadBackup(Authentication authentication, @RequestBody LeaveBackupRequest request) {
		return backups.replace(authentication.getName(), request);
	}

	@PostMapping("/reset")
	public LeaveDocumentDto reset(Authentication authentication) {
		return backups.reset(authentication.getName());
	}
}

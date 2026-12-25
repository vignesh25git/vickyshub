package com.vickyshub.grocery.backup;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grocery")
public class BackupController {

	private final BackupService backups;

	public BackupController(BackupService backups) {
		this.backups = backups;
	}

	@PostMapping("/backup")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void loadBackup(Authentication authentication, @RequestBody BackupRequest request) {
		backups.load(authentication.getName(), request);
	}
}

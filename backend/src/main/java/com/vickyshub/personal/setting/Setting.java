package com.vickyshub.personal.setting;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "PersonalSetting")
@Table(catalog = "persona", name = "setting")
public class Setting {

	@Id
	private Long userId;

	@Column(name = "dark_mode", nullable = false)
	private boolean darkMode;

	@Column(name = "auto_export", nullable = false)
	private boolean autoExport;

	@Column(name = "last_auto_export")
	private Instant lastAutoExport;

	@Column(name = "currency", nullable = false, length = 8)
	private String currency;

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public boolean isDarkMode() { return darkMode; }
	public void setDarkMode(boolean darkMode) { this.darkMode = darkMode; }

	public boolean isAutoExport() { return autoExport; }
	public void setAutoExport(boolean autoExport) { this.autoExport = autoExport; }

	public Instant getLastAutoExport() { return lastAutoExport; }
	public void setLastAutoExport(Instant lastAutoExport) { this.lastAutoExport = lastAutoExport; }

	public String getCurrency() { return currency; }
	public void setCurrency(String currency) { this.currency = currency; }

}

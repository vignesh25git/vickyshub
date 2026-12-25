package com.vickyshub.tax.setting;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "tax", name = "setting")
public class TaxSetting {

	@Id
	private Long userId;

	@Column(name = "current_fy", nullable = false, length = 16)
	private String currentFy;

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCurrentFy() { return currentFy; }
	public void setCurrentFy(String currentFy) { this.currentFy = currentFy; }

}

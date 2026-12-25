package com.vickyshub.personal.utility;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "utility_family")
public class UtilityFamily {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "name", nullable = false, length = 160)
	private String name;

	@Column(name = "utility_type", length = 40)
	private String utilityType;

	@Column(name = "account", length = 80)
	private String account;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getUtilityType() { return utilityType; }
	public void setUtilityType(String utilityType) { this.utilityType = utilityType; }

	public String getAccount() { return account; }
	public void setAccount(String account) { this.account = account; }

}

package com.vickyshub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "tax_family")
public class PersonaTaxFamily {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "tax_type", nullable = false, length = 40)
	private String taxType;

	@Column(name = "account", length = 80)
	private String account;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getTaxType() { return taxType; }
	public void setTaxType(String taxType) { this.taxType = taxType; }

	public String getAccount() { return account; }
	public void setAccount(String account) { this.account = account; }

}

package com.vickyshub.tax.property;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "tax", name = "property")
public class TaxProperty {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "year_id", nullable = false)
	private Long yearId;

	@Column(name = "name", nullable = false, length = 160)
	private String name;

	@Column(name = "prop_type", nullable = false, length = 16)
	private String propType;

	@Column(name = "rent", nullable = false, precision = 12, scale = 2)
	private BigDecimal rent;

	@Column(name = "muni", nullable = false, precision = 12, scale = 2)
	private BigDecimal muni;

	@Column(name = "has_loan", nullable = false)
	private boolean hasLoan;

	@Column(name = "interest", nullable = false, precision = 12, scale = 2)
	private BigDecimal interest;

	@Column(name = "principal", nullable = false, precision = 12, scale = 2)
	private BigDecimal principal;

	@Column(name = "in_calc", nullable = false)
	private boolean inCalc;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public Long getYearId() { return yearId; }
	public void setYearId(Long yearId) { this.yearId = yearId; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getPropType() { return propType; }
	public void setPropType(String propType) { this.propType = propType; }

	public BigDecimal getRent() { return rent; }
	public void setRent(BigDecimal rent) { this.rent = rent; }

	public BigDecimal getMuni() { return muni; }
	public void setMuni(BigDecimal muni) { this.muni = muni; }

	public boolean isHasLoan() { return hasLoan; }
	public void setHasLoan(boolean hasLoan) { this.hasLoan = hasLoan; }

	public BigDecimal getInterest() { return interest; }
	public void setInterest(BigDecimal interest) { this.interest = interest; }

	public BigDecimal getPrincipal() { return principal; }
	public void setPrincipal(BigDecimal principal) { this.principal = principal; }

	public boolean isInCalc() { return inCalc; }
	public void setInCalc(boolean inCalc) { this.inCalc = inCalc; }

}

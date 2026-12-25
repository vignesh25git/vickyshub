package com.vickyshub.tax.rule;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "tax", name = "fy_rule")
public class TaxFyRule {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "fy_key", nullable = false, length = 16)
	private String fyKey;

	@Column(name = "label", length = 80)
	private String label;

	@Column(name = "start_year")
	private Integer startYear;

	@Column(name = "std_new", precision = 12, scale = 2)
	private BigDecimal stdNew;

	@Column(name = "std_old", precision = 12, scale = 2)
	private BigDecimal stdOld;

	@Column(name = "rebate_new_limit", precision = 12, scale = 2)
	private BigDecimal rebateNewLimit;

	@Column(name = "rebate_new_max", precision = 12, scale = 2)
	private BigDecimal rebateNewMax;

	@Column(name = "rebate_old_limit", precision = 12, scale = 2)
	private BigDecimal rebateOldLimit;

	@Column(name = "rebate_old_max", precision = 12, scale = 2)
	private BigDecimal rebateOldMax;

	@Column(name = "food_cap", precision = 12, scale = 2)
	private BigDecimal foodCap;

	@Column(name = "food_new")
	private Boolean foodNew;

	@Column(name = "stcg_eq", precision = 8, scale = 4)
	private BigDecimal stcgEq;

	@Column(name = "ltcg_eq", precision = 8, scale = 4)
	private BigDecimal ltcgEq;

	@Column(name = "ltcg_ex", precision = 12, scale = 2)
	private BigDecimal ltcgEx;

	@Column(name = "ltcg_ot", precision = 8, scale = 4)
	private BigDecimal ltcgOt;

	@Column(name = "new_slabs", columnDefinition = "TEXT")
	private String newSlabs;

	@Column(name = "old_slabs", columnDefinition = "TEXT")
	private String oldSlabs;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getFyKey() { return fyKey; }
	public void setFyKey(String fyKey) { this.fyKey = fyKey; }

	public String getLabel() { return label; }
	public void setLabel(String label) { this.label = label; }

	public Integer getStartYear() { return startYear; }
	public void setStartYear(Integer startYear) { this.startYear = startYear; }

	public BigDecimal getStdNew() { return stdNew; }
	public void setStdNew(BigDecimal stdNew) { this.stdNew = stdNew; }

	public BigDecimal getStdOld() { return stdOld; }
	public void setStdOld(BigDecimal stdOld) { this.stdOld = stdOld; }

	public BigDecimal getRebateNewLimit() { return rebateNewLimit; }
	public void setRebateNewLimit(BigDecimal rebateNewLimit) { this.rebateNewLimit = rebateNewLimit; }

	public BigDecimal getRebateNewMax() { return rebateNewMax; }
	public void setRebateNewMax(BigDecimal rebateNewMax) { this.rebateNewMax = rebateNewMax; }

	public BigDecimal getRebateOldLimit() { return rebateOldLimit; }
	public void setRebateOldLimit(BigDecimal rebateOldLimit) { this.rebateOldLimit = rebateOldLimit; }

	public BigDecimal getRebateOldMax() { return rebateOldMax; }
	public void setRebateOldMax(BigDecimal rebateOldMax) { this.rebateOldMax = rebateOldMax; }

	public BigDecimal getFoodCap() { return foodCap; }
	public void setFoodCap(BigDecimal foodCap) { this.foodCap = foodCap; }

	public Boolean getFoodNew() { return foodNew; }
	public void setFoodNew(Boolean foodNew) { this.foodNew = foodNew; }

	public BigDecimal getStcgEq() { return stcgEq; }
	public void setStcgEq(BigDecimal stcgEq) { this.stcgEq = stcgEq; }

	public BigDecimal getLtcgEq() { return ltcgEq; }
	public void setLtcgEq(BigDecimal ltcgEq) { this.ltcgEq = ltcgEq; }

	public BigDecimal getLtcgEx() { return ltcgEx; }
	public void setLtcgEx(BigDecimal ltcgEx) { this.ltcgEx = ltcgEx; }

	public BigDecimal getLtcgOt() { return ltcgOt; }
	public void setLtcgOt(BigDecimal ltcgOt) { this.ltcgOt = ltcgOt; }

	public String getNewSlabs() { return newSlabs; }
	public void setNewSlabs(String newSlabs) { this.newSlabs = newSlabs; }

	public String getOldSlabs() { return oldSlabs; }
	public void setOldSlabs(String oldSlabs) { this.oldSlabs = oldSlabs; }

}

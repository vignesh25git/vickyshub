package com.vickyshub.tax.earning;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "tax", name = "month_earning")
public class TaxMonthEarning {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "year_id", nullable = false)
	private Long yearId;

	@Column(name = "month_index", nullable = false)
	private int monthIndex;

	@Column(name = "basic", nullable = false, precision = 12, scale = 2)
	private BigDecimal basic;

	@Column(name = "hra", nullable = false, precision = 12, scale = 2)
	private BigDecimal hra;

	@Column(name = "special", nullable = false, precision = 12, scale = 2)
	private BigDecimal special;

	@Column(name = "conveyance", nullable = false, precision = 12, scale = 2)
	private BigDecimal conveyance;

	@Column(name = "medical", nullable = false, precision = 12, scale = 2)
	private BigDecimal medical;

	@Column(name = "payout", nullable = false, precision = 12, scale = 2)
	private BigDecimal payout;

	@Column(name = "arrears", nullable = false, precision = 12, scale = 2)
	private BigDecimal arrears;

	@Column(name = "food", nullable = false, precision = 12, scale = 2)
	private BigDecimal food;

	@Column(name = "pf", nullable = false, precision = 12, scale = 2)
	private BigDecimal pf;

	@Column(name = "vpf", nullable = false, precision = 12, scale = 2)
	private BigDecimal vpf;

	@Column(name = "pt", nullable = false, precision = 12, scale = 2)
	private BigDecimal pt;

	@Column(name = "it", nullable = false, precision = 12, scale = 2)
	private BigDecimal it;

	@Column(name = "hra_ex", nullable = false, precision = 12, scale = 2)
	private BigDecimal hraEx;

	@Column(name = "food_ex", nullable = false, precision = 12, scale = 2)
	private BigDecimal foodEx;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public Long getYearId() { return yearId; }
	public void setYearId(Long yearId) { this.yearId = yearId; }

	public int getMonthIndex() { return monthIndex; }
	public void setMonthIndex(int monthIndex) { this.monthIndex = monthIndex; }

	public BigDecimal getBasic() { return basic; }
	public void setBasic(BigDecimal basic) { this.basic = basic; }

	public BigDecimal getHra() { return hra; }
	public void setHra(BigDecimal hra) { this.hra = hra; }

	public BigDecimal getSpecial() { return special; }
	public void setSpecial(BigDecimal special) { this.special = special; }

	public BigDecimal getConveyance() { return conveyance; }
	public void setConveyance(BigDecimal conveyance) { this.conveyance = conveyance; }

	public BigDecimal getMedical() { return medical; }
	public void setMedical(BigDecimal medical) { this.medical = medical; }

	public BigDecimal getPayout() { return payout; }
	public void setPayout(BigDecimal payout) { this.payout = payout; }

	public BigDecimal getArrears() { return arrears; }
	public void setArrears(BigDecimal arrears) { this.arrears = arrears; }

	public BigDecimal getFood() { return food; }
	public void setFood(BigDecimal food) { this.food = food; }

	public BigDecimal getPf() { return pf; }
	public void setPf(BigDecimal pf) { this.pf = pf; }

	public BigDecimal getVpf() { return vpf; }
	public void setVpf(BigDecimal vpf) { this.vpf = vpf; }

	public BigDecimal getPt() { return pt; }
	public void setPt(BigDecimal pt) { this.pt = pt; }

	public BigDecimal getIt() { return it; }
	public void setIt(BigDecimal it) { this.it = it; }

	public BigDecimal getHraEx() { return hraEx; }
	public void setHraEx(BigDecimal hraEx) { this.hraEx = hraEx; }

	public BigDecimal getFoodEx() { return foodEx; }
	public void setFoodEx(BigDecimal foodEx) { this.foodEx = foodEx; }

}

package com.vickyshub.tax.year;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "tax", name = "year")
public class TaxYear {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "fy_key", nullable = false, length = 16)
	private String fyKey;

	@Column(name = "regime", nullable = false, length = 8)
	private String regime;

	@Column(name = "employer", length = 120)
	private String employer;

	@Column(name = "metro", nullable = false)
	private boolean metro;

	@Column(name = "food_add_to_gross", nullable = false)
	private boolean foodAddToGross;

	@Column(name = "pt_deduct", nullable = false)
	private boolean ptDeduct;

	@Column(name = "actual_till")
	private Integer actualTill;

	@Column(name = "take_home_month", nullable = false)
	private int takeHomeMonth;

	@Column(name = "rent_paid", nullable = false, precision = 12, scale = 2)
	private BigDecimal rentPaid;

	@Column(name = "edu_loan", nullable = false, precision = 12, scale = 2)
	private BigDecimal eduLoan;

	@Column(name = "donation", nullable = false, precision = 12, scale = 2)
	private BigDecimal donation;

	@Column(name = "house_loan_prev", nullable = false, precision = 12, scale = 2)
	private BigDecimal houseLoanPrev;

	@Column(name = "prof_tax", nullable = false, precision = 12, scale = 2)
	private BigDecimal profTax;

	@Column(name = "earn_cols", columnDefinition = "TEXT")
	private String earnCols;

	@Column(name = "props_seeded", nullable = false)
	private boolean propsSeeded;

	@Column(name = "new_slabs", columnDefinition = "TEXT")
	private String newSlabs;

	@Column(name = "old_slabs", columnDefinition = "TEXT")
	private String oldSlabs;

	@Column(name = "std_new", precision = 12, scale = 2)
	private BigDecimal stdNew;

	@Column(name = "std_old", precision = 12, scale = 2)
	private BigDecimal stdOld;

	@Column(name = "food_cap", precision = 12, scale = 2)
	private BigDecimal foodCap;

	@Column(name = "food_new")
	private Boolean foodNew;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getFyKey() { return fyKey; }
	public void setFyKey(String fyKey) { this.fyKey = fyKey; }

	public String getRegime() { return regime; }
	public void setRegime(String regime) { this.regime = regime; }

	public String getEmployer() { return employer; }
	public void setEmployer(String employer) { this.employer = employer; }

	public boolean isMetro() { return metro; }
	public void setMetro(boolean metro) { this.metro = metro; }

	public boolean isFoodAddToGross() { return foodAddToGross; }
	public void setFoodAddToGross(boolean foodAddToGross) { this.foodAddToGross = foodAddToGross; }

	public boolean isPtDeduct() { return ptDeduct; }
	public void setPtDeduct(boolean ptDeduct) { this.ptDeduct = ptDeduct; }

	public Integer getActualTill() { return actualTill; }
	public void setActualTill(Integer actualTill) { this.actualTill = actualTill; }

	public int getTakeHomeMonth() { return takeHomeMonth; }
	public void setTakeHomeMonth(int takeHomeMonth) { this.takeHomeMonth = takeHomeMonth; }

	public BigDecimal getRentPaid() { return rentPaid; }
	public void setRentPaid(BigDecimal rentPaid) { this.rentPaid = rentPaid; }

	public BigDecimal getEduLoan() { return eduLoan; }
	public void setEduLoan(BigDecimal eduLoan) { this.eduLoan = eduLoan; }

	public BigDecimal getDonation() { return donation; }
	public void setDonation(BigDecimal donation) { this.donation = donation; }

	public BigDecimal getHouseLoanPrev() { return houseLoanPrev; }
	public void setHouseLoanPrev(BigDecimal houseLoanPrev) { this.houseLoanPrev = houseLoanPrev; }

	public BigDecimal getProfTax() { return profTax; }
	public void setProfTax(BigDecimal profTax) { this.profTax = profTax; }

	public String getEarnCols() { return earnCols; }
	public void setEarnCols(String earnCols) { this.earnCols = earnCols; }

	public boolean isPropsSeeded() { return propsSeeded; }
	public void setPropsSeeded(boolean propsSeeded) { this.propsSeeded = propsSeeded; }

	public String getNewSlabs() { return newSlabs; }
	public void setNewSlabs(String newSlabs) { this.newSlabs = newSlabs; }

	public String getOldSlabs() { return oldSlabs; }
	public void setOldSlabs(String oldSlabs) { this.oldSlabs = oldSlabs; }

	public BigDecimal getStdNew() { return stdNew; }
	public void setStdNew(BigDecimal stdNew) { this.stdNew = stdNew; }

	public BigDecimal getStdOld() { return stdOld; }
	public void setStdOld(BigDecimal stdOld) { this.stdOld = stdOld; }

	public BigDecimal getFoodCap() { return foodCap; }
	public void setFoodCap(BigDecimal foodCap) { this.foodCap = foodCap; }

	public Boolean getFoodNew() { return foodNew; }
	public void setFoodNew(Boolean foodNew) { this.foodNew = foodNew; }

}

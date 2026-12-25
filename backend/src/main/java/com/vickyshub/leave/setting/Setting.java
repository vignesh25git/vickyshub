package com.vickyshub.leave.setting;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(catalog = "leave", name = "setting")
public class Setting {

	@Id
	private Long userId;

	@Column(nullable = false)
	private int year;

	@Column(nullable = false, precision = 6, scale = 1)
	private BigDecimal clAllocation;

	@Column(nullable = false, precision = 6, scale = 1)
	private BigDecimal elAccrual;

	@Column(nullable = false, precision = 6, scale = 1)
	private BigDecimal slAccrual;

	@Column(nullable = false, precision = 6, scale = 1)
	private BigDecimal slMax;

	@Column(nullable = false)
	private boolean carryForward;

	@Column(nullable = false, precision = 6, scale = 1)
	private BigDecimal elBroughtForward;

	@Column(nullable = false, length = 20)
	private String weekends;

	@Column(nullable = false, length = 16)
	private String theme;

	@Column(nullable = false, length = 16)
	private String colorHoliday;

	@Column(nullable = false, length = 16)
	private String colorPlanned;

	@Column(nullable = false, length = 16)
	private String colorActual;

	@Column(nullable = false)
	private LocalDate openingAsOf;

	@Column(nullable = false, precision = 6, scale = 1)
	private BigDecimal clAvailable;

	@Column(nullable = false, precision = 6, scale = 1)
	private BigDecimal elCarry;

	@Column(nullable = false, precision = 6, scale = 1)
	private BigDecimal elYear;

	@Column(nullable = false, precision = 6, scale = 1)
	private BigDecimal slAvailable;

	@Column(nullable = false)
	private LocalDate slAsOf;

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public int getYear() {
		return year;
	}

	public void setYear(int year) {
		this.year = year;
	}

	public BigDecimal getClAllocation() {
		return clAllocation;
	}

	public void setClAllocation(BigDecimal clAllocation) {
		this.clAllocation = clAllocation;
	}

	public BigDecimal getElAccrual() {
		return elAccrual;
	}

	public void setElAccrual(BigDecimal elAccrual) {
		this.elAccrual = elAccrual;
	}

	public BigDecimal getSlAccrual() {
		return slAccrual;
	}

	public void setSlAccrual(BigDecimal slAccrual) {
		this.slAccrual = slAccrual;
	}

	public BigDecimal getSlMax() {
		return slMax;
	}

	public void setSlMax(BigDecimal slMax) {
		this.slMax = slMax;
	}

	public boolean isCarryForward() {
		return carryForward;
	}

	public void setCarryForward(boolean carryForward) {
		this.carryForward = carryForward;
	}

	public BigDecimal getElBroughtForward() {
		return elBroughtForward;
	}

	public void setElBroughtForward(BigDecimal elBroughtForward) {
		this.elBroughtForward = elBroughtForward;
	}

	public String getWeekends() {
		return weekends;
	}

	public void setWeekends(String weekends) {
		this.weekends = weekends;
	}

	public String getTheme() {
		return theme;
	}

	public void setTheme(String theme) {
		this.theme = theme;
	}

	public String getColorHoliday() {
		return colorHoliday;
	}

	public void setColorHoliday(String colorHoliday) {
		this.colorHoliday = colorHoliday;
	}

	public String getColorPlanned() {
		return colorPlanned;
	}

	public void setColorPlanned(String colorPlanned) {
		this.colorPlanned = colorPlanned;
	}

	public String getColorActual() {
		return colorActual;
	}

	public void setColorActual(String colorActual) {
		this.colorActual = colorActual;
	}

	public LocalDate getOpeningAsOf() {
		return openingAsOf;
	}

	public void setOpeningAsOf(LocalDate openingAsOf) {
		this.openingAsOf = openingAsOf;
	}

	public BigDecimal getClAvailable() {
		return clAvailable;
	}

	public void setClAvailable(BigDecimal clAvailable) {
		this.clAvailable = clAvailable;
	}

	public BigDecimal getElCarry() {
		return elCarry;
	}

	public void setElCarry(BigDecimal elCarry) {
		this.elCarry = elCarry;
	}

	public BigDecimal getElYear() {
		return elYear;
	}

	public void setElYear(BigDecimal elYear) {
		this.elYear = elYear;
	}

	public BigDecimal getSlAvailable() {
		return slAvailable;
	}

	public void setSlAvailable(BigDecimal slAvailable) {
		this.slAvailable = slAvailable;
	}

	public LocalDate getSlAsOf() {
		return slAsOf;
	}

	public void setSlAsOf(LocalDate slAsOf) {
		this.slAsOf = slAsOf;
	}
}

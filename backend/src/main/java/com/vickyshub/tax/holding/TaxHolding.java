package com.vickyshub.tax.holding;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "tax", name = "holding")
public class TaxHolding {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "hold_type", length = 32)
	private String holdType;

	@Column(name = "name", nullable = false, length = 160)
	private String name;

	@Column(name = "buy_date")
	private LocalDate buyDate;

	@Column(name = "qty", nullable = false, precision = 16, scale = 4)
	private BigDecimal qty;

	@Column(name = "price", nullable = false, precision = 16, scale = 4)
	private BigDecimal price;

	@Column(name = "charges", nullable = false, precision = 12, scale = 2)
	private BigDecimal charges;

	@Column(name = "fmv", nullable = false, precision = 16, scale = 4)
	private BigDecimal fmv;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getHoldType() { return holdType; }
	public void setHoldType(String holdType) { this.holdType = holdType; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public LocalDate getBuyDate() { return buyDate; }
	public void setBuyDate(LocalDate buyDate) { this.buyDate = buyDate; }

	public BigDecimal getQty() { return qty; }
	public void setQty(BigDecimal qty) { this.qty = qty; }

	public BigDecimal getPrice() { return price; }
	public void setPrice(BigDecimal price) { this.price = price; }

	public BigDecimal getCharges() { return charges; }
	public void setCharges(BigDecimal charges) { this.charges = charges; }

	public BigDecimal getFmv() { return fmv; }
	public void setFmv(BigDecimal fmv) { this.fmv = fmv; }

}

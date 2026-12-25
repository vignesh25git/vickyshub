package com.vickyshub.health.vital;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "health", name = "vital")
public class Vital {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false, length = 64)
	private String code;

	@Column(name = "reading_date", nullable = false)
	private LocalDate readingDate;

	@Column(name = "reading_time", length = 16)
	private String readingTime;

	@Column(length = 32)
	private String bp;

	@Column(length = 32)
	private String sugar;

	@Column(length = 32)
	private String spo2;

	@Column(length = 32)
	private String temp;

	@Column(length = 32)
	private String pulse;

	@Column(columnDefinition = "TEXT")
	private String comment;

	@Column(name = "created_at")
	private Instant createdAt;

	public Long getId() { return id; }
	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }
	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }
	public LocalDate getReadingDate() { return readingDate; }
	public void setReadingDate(LocalDate readingDate) { this.readingDate = readingDate; }
	public String getReadingTime() { return readingTime; }
	public void setReadingTime(String readingTime) { this.readingTime = readingTime; }
	public String getBp() { return bp; }
	public void setBp(String bp) { this.bp = bp; }
	public String getSugar() { return sugar; }
	public void setSugar(String sugar) { this.sugar = sugar; }
	public String getSpo2() { return spo2; }
	public void setSpo2(String spo2) { this.spo2 = spo2; }
	public String getTemp() { return temp; }
	public void setTemp(String temp) { this.temp = temp; }
	public String getPulse() { return pulse; }
	public void setPulse(String pulse) { this.pulse = pulse; }
	public String getComment() { return comment; }
	public void setComment(String comment) { this.comment = comment; }
	public Instant getCreatedAt() { return createdAt; }
	public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}

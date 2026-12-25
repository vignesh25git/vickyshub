package com.vickyshub.health.medicine;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "health", name = "medicine")
public class Medicine {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false, length = 64)
	private String code;

	@Column(nullable = false, length = 160)
	private String name;

	@Column(length = 80)
	private String strength;

	@Column(length = 40)
	private String type;

	@Column(length = 160)
	private String purpose;

	@Column(length = 32)
	private String morning;

	@Column(length = 32)
	private String afternoon;

	@Column(length = 32)
	private String night;

	@Column(length = 80)
	private String timing;

	@Column(length = 32)
	private String frequency;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	@Column(name = "prescribed_by", length = 120)
	private String prescribedBy;

	@Column(columnDefinition = "TEXT")
	private String remarks;

	@Column(nullable = false, length = 20)
	private String status;

	@Column(name = "updated_at")
	private Instant updatedAt;

	public Long getId() { return id; }
	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }
	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getStrength() { return strength; }
	public void setStrength(String strength) { this.strength = strength; }
	public String getType() { return type; }
	public void setType(String type) { this.type = type; }
	public String getPurpose() { return purpose; }
	public void setPurpose(String purpose) { this.purpose = purpose; }
	public String getMorning() { return morning; }
	public void setMorning(String morning) { this.morning = morning; }
	public String getAfternoon() { return afternoon; }
	public void setAfternoon(String afternoon) { this.afternoon = afternoon; }
	public String getNight() { return night; }
	public void setNight(String night) { this.night = night; }
	public String getTiming() { return timing; }
	public void setTiming(String timing) { this.timing = timing; }
	public String getFrequency() { return frequency; }
	public void setFrequency(String frequency) { this.frequency = frequency; }
	public LocalDate getStartDate() { return startDate; }
	public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
	public LocalDate getEndDate() { return endDate; }
	public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
	public String getPrescribedBy() { return prescribedBy; }
	public void setPrescribedBy(String prescribedBy) { this.prescribedBy = prescribedBy; }
	public String getRemarks() { return remarks; }
	public void setRemarks(String remarks) { this.remarks = remarks; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public Instant getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}

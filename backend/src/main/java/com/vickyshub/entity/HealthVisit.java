package com.vickyshub.entity;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "health", name = "visit")
public class HealthVisit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false, length = 64)
	private String code;

	@Column(name = "visit_date", nullable = false)
	private LocalDate visitDate;

	@Column(name = "visit_time", length = 16)
	private String visitTime;

	@Column(length = 160)
	private String hospital;

	@Column(length = 120)
	private String doctor;

	@Column(length = 120)
	private String spec;

	@Column(length = 240)
	private String reason;

	@Column(columnDefinition = "TEXT")
	private String symptoms;

	@Column(columnDefinition = "TEXT")
	private String diagnosis;

	@Column(length = 32)
	private String bp;

	@Column(length = 32)
	private String sugar;

	@Column(length = 32)
	private String weight;

	@Column(length = 32)
	private String temp;

	@Column(length = 32)
	private String o2;

	@Column(columnDefinition = "TEXT")
	private String notes;

	@Column(name = "next_review")
	private LocalDate nextReview;

	@Column(name = "created_at")
	private Instant createdAt;

	public Long getId() { return id; }
	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }
	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }
	public LocalDate getVisitDate() { return visitDate; }
	public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }
	public String getVisitTime() { return visitTime; }
	public void setVisitTime(String visitTime) { this.visitTime = visitTime; }
	public String getHospital() { return hospital; }
	public void setHospital(String hospital) { this.hospital = hospital; }
	public String getDoctor() { return doctor; }
	public void setDoctor(String doctor) { this.doctor = doctor; }
	public String getSpec() { return spec; }
	public void setSpec(String spec) { this.spec = spec; }
	public String getReason() { return reason; }
	public void setReason(String reason) { this.reason = reason; }
	public String getSymptoms() { return symptoms; }
	public void setSymptoms(String symptoms) { this.symptoms = symptoms; }
	public String getDiagnosis() { return diagnosis; }
	public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
	public String getBp() { return bp; }
	public void setBp(String bp) { this.bp = bp; }
	public String getSugar() { return sugar; }
	public void setSugar(String sugar) { this.sugar = sugar; }
	public String getWeight() { return weight; }
	public void setWeight(String weight) { this.weight = weight; }
	public String getTemp() { return temp; }
	public void setTemp(String temp) { this.temp = temp; }
	public String getO2() { return o2; }
	public void setO2(String o2) { this.o2 = o2; }
	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }
	public LocalDate getNextReview() { return nextReview; }
	public void setNextReview(LocalDate nextReview) { this.nextReview = nextReview; }
	public Instant getCreatedAt() { return createdAt; }
	public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}

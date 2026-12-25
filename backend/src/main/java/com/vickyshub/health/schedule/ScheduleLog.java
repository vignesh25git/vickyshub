package com.vickyshub.health.schedule;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "health", name = "schedule_log")
public class ScheduleLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(name = "medicine_id", nullable = false)
	private Long medicineId;

	@Column(name = "log_date", nullable = false)
	private LocalDate logDate;

	@Column(nullable = false, length = 20)
	private String slot;

	@Column(length = 32)
	private String dose;

	@Column(name = "taken_at")
	private Instant takenAt;

	public Long getId() { return id; }
	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }
	public Long getMedicineId() { return medicineId; }
	public void setMedicineId(Long medicineId) { this.medicineId = medicineId; }
	public LocalDate getLogDate() { return logDate; }
	public void setLogDate(LocalDate logDate) { this.logDate = logDate; }
	public String getSlot() { return slot; }
	public void setSlot(String slot) { this.slot = slot; }
	public String getDose() { return dose; }
	public void setDose(String dose) { this.dose = dose; }
	public Instant getTakenAt() { return takenAt; }
	public void setTakenAt(Instant takenAt) { this.takenAt = takenAt; }
}

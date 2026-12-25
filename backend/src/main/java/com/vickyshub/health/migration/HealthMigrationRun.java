package com.vickyshub.health.migration;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "HealthMigrationRun")
@Table(catalog = "health", name = "migration_run")
public class HealthMigrationRun {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false, length = 32)
	private String status;

	@Column(nullable = false)
	private Instant startedAt;

	private Instant finishedAt;

	@Column(nullable = false)
	private int visitCountBefore;
	@Column(nullable = false)
	private int visitCountAfter;
	@Column(nullable = false)
	private int medicineCountBefore;
	@Column(nullable = false)
	private int medicineCountAfter;
	@Column(nullable = false)
	private int scheduleCountBefore;
	@Column(nullable = false)
	private int scheduleCountAfter;
	@Column(nullable = false)
	private int inventoryCountBefore;
	@Column(nullable = false)
	private int inventoryCountAfter;
	@Column(nullable = false)
	private int vitalCountBefore;
	@Column(nullable = false)
	private int vitalCountAfter;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal inventoryQtyBefore = BigDecimal.ZERO;
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal inventoryQtyAfter = BigDecimal.ZERO;

	@Column(nullable = false)
	private boolean jsonImportDone;

	@Column(length = 500)
	private String message;

	public Long getId() { return id; }
	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public Instant getStartedAt() { return startedAt; }
	public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
	public Instant getFinishedAt() { return finishedAt; }
	public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
	public int getVisitCountBefore() { return visitCountBefore; }
	public void setVisitCountBefore(int visitCountBefore) { this.visitCountBefore = visitCountBefore; }
	public int getVisitCountAfter() { return visitCountAfter; }
	public void setVisitCountAfter(int visitCountAfter) { this.visitCountAfter = visitCountAfter; }
	public int getMedicineCountBefore() { return medicineCountBefore; }
	public void setMedicineCountBefore(int medicineCountBefore) { this.medicineCountBefore = medicineCountBefore; }
	public int getMedicineCountAfter() { return medicineCountAfter; }
	public void setMedicineCountAfter(int medicineCountAfter) { this.medicineCountAfter = medicineCountAfter; }
	public int getScheduleCountBefore() { return scheduleCountBefore; }
	public void setScheduleCountBefore(int scheduleCountBefore) { this.scheduleCountBefore = scheduleCountBefore; }
	public int getScheduleCountAfter() { return scheduleCountAfter; }
	public void setScheduleCountAfter(int scheduleCountAfter) { this.scheduleCountAfter = scheduleCountAfter; }
	public int getInventoryCountBefore() { return inventoryCountBefore; }
	public void setInventoryCountBefore(int inventoryCountBefore) { this.inventoryCountBefore = inventoryCountBefore; }
	public int getInventoryCountAfter() { return inventoryCountAfter; }
	public void setInventoryCountAfter(int inventoryCountAfter) { this.inventoryCountAfter = inventoryCountAfter; }
	public int getVitalCountBefore() { return vitalCountBefore; }
	public void setVitalCountBefore(int vitalCountBefore) { this.vitalCountBefore = vitalCountBefore; }
	public int getVitalCountAfter() { return vitalCountAfter; }
	public void setVitalCountAfter(int vitalCountAfter) { this.vitalCountAfter = vitalCountAfter; }
	public BigDecimal getInventoryQtyBefore() { return inventoryQtyBefore; }
	public void setInventoryQtyBefore(BigDecimal inventoryQtyBefore) { this.inventoryQtyBefore = inventoryQtyBefore; }
	public BigDecimal getInventoryQtyAfter() { return inventoryQtyAfter; }
	public void setInventoryQtyAfter(BigDecimal inventoryQtyAfter) { this.inventoryQtyAfter = inventoryQtyAfter; }
	public boolean isJsonImportDone() { return jsonImportDone; }
	public void setJsonImportDone(boolean jsonImportDone) { this.jsonImportDone = jsonImportDone; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
}

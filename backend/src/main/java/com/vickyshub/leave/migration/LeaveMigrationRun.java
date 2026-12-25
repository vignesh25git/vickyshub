package com.vickyshub.leave.migration;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "LeaveMigrationRun")
@Table(catalog = "leave", name = "migration_run")
public class LeaveMigrationRun {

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
	private int holidayCountBefore;
	@Column(nullable = false)
	private int holidayCountAfter;
	@Column(nullable = false)
	private int plannedCountBefore;
	@Column(nullable = false)
	private int plannedCountAfter;
	@Column(nullable = false)
	private int actualCountBefore;
	@Column(nullable = false)
	private int actualCountAfter;
	@Column(nullable = false)
	private int noteCountBefore;
	@Column(nullable = false)
	private int noteCountAfter;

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
	public int getHolidayCountBefore() { return holidayCountBefore; }
	public void setHolidayCountBefore(int holidayCountBefore) { this.holidayCountBefore = holidayCountBefore; }
	public int getHolidayCountAfter() { return holidayCountAfter; }
	public void setHolidayCountAfter(int holidayCountAfter) { this.holidayCountAfter = holidayCountAfter; }
	public int getPlannedCountBefore() { return plannedCountBefore; }
	public void setPlannedCountBefore(int plannedCountBefore) { this.plannedCountBefore = plannedCountBefore; }
	public int getPlannedCountAfter() { return plannedCountAfter; }
	public void setPlannedCountAfter(int plannedCountAfter) { this.plannedCountAfter = plannedCountAfter; }
	public int getActualCountBefore() { return actualCountBefore; }
	public void setActualCountBefore(int actualCountBefore) { this.actualCountBefore = actualCountBefore; }
	public int getActualCountAfter() { return actualCountAfter; }
	public void setActualCountAfter(int actualCountAfter) { this.actualCountAfter = actualCountAfter; }
	public int getNoteCountBefore() { return noteCountBefore; }
	public void setNoteCountBefore(int noteCountBefore) { this.noteCountBefore = noteCountBefore; }
	public int getNoteCountAfter() { return noteCountAfter; }
	public void setNoteCountAfter(int noteCountAfter) { this.noteCountAfter = noteCountAfter; }
	public boolean isJsonImportDone() { return jsonImportDone; }
	public void setJsonImportDone(boolean jsonImportDone) { this.jsonImportDone = jsonImportDone; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
}

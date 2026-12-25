package com.vickyshub.personal.reminder;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(catalog = "persona", name = "reminder")
public class Reminder {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "code", nullable = false, length = 64)
	private String code;

	@Column(name = "title", nullable = false, length = 160)
	private String title;

	@Column(name = "due_date")
	private LocalDate dueDate;

	@Column(name = "notes", columnDefinition = "TEXT")
	private String notes;

	@Column(name = "done", nullable = false)
	private boolean done;

	public Long getId() { return id; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getCode() { return code; }
	public void setCode(String code) { this.code = code; }

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }

	public LocalDate getDueDate() { return dueDate; }
	public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }

	public boolean isDone() { return done; }
	public void setDone(boolean done) { this.done = done; }

}

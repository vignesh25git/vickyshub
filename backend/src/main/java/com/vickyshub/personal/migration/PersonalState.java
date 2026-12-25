package com.vickyshub.personal.migration;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity(name = "PersonalState")
@Table(catalog = "vickyshub", name = "personal_state")
public class PersonalState {

	@Id
	private Long userId;

	@Lob
	@Column(nullable = false, columnDefinition = "LONGTEXT")
	private String payload;

	@Column(nullable = false)
	private Instant updatedAt;

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getPayload() {
		return payload;
	}

	public void setPayload(String payload) {
		this.payload = payload;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}
}

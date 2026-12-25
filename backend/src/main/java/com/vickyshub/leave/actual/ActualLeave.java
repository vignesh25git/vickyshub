package com.vickyshub.leave.actual;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(catalog = "leave", name = "actual_leave")
public class ActualLeave {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(name = "leave_date", nullable = false)
	private LocalDate leaveDate;

	@Column(nullable = false, length = 8)
	private String type;

	@Column(nullable = false)
	private boolean halfDay;

	@Column(nullable = false, length = 240)
	private String reason;

	@Column(name = "from_plan_id")
	private Long fromPlanId;

	public Long getId() {
		return id;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public LocalDate getLeaveDate() {
		return leaveDate;
	}

	public void setLeaveDate(LocalDate leaveDate) {
		this.leaveDate = leaveDate;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public boolean isHalfDay() {
		return halfDay;
	}

	public void setHalfDay(boolean halfDay) {
		this.halfDay = halfDay;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Long getFromPlanId() {
		return fromPlanId;
	}

	public void setFromPlanId(Long fromPlanId) {
		this.fromPlanId = fromPlanId;
	}
}

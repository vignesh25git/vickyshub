package com.vickyshub.leave.actual;

import com.vickyshub.exception.ApiException;
import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveMapper;
import com.vickyshub.leave.common.LeaveStore;
import com.vickyshub.leave.dashboard.LeaveValidationDto;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActualLeaveService {

	private final LeaveStore store;
	private final ActualLeaveRepository actuals;
	private final LeaveMapper mapper;
	private final LeaveCalc calc;

	public ActualLeaveService(LeaveStore store, ActualLeaveRepository actuals, LeaveMapper mapper, LeaveCalc calc) {
		this.store = store;
		this.actuals = actuals;
		this.mapper = mapper;
		this.calc = calc;
	}

	public List<ActualLeaveDto> list(String username) {
		return store.document(username).actualLeaves();
	}

	public LeaveValidationDto validate(String username, String id, ActualLeaveRequest request) {
		return calc.validateActual(store.document(username), id, request.date(), request.type(), request.halfDay());
	}

	@Transactional
	public ActualLeaveDto create(String username, ActualLeaveRequest request) {
		Long userId = store.userId(username);
		LeaveValidationDto validation = calc.validateActual(store.document(userId), null, request.date(), request.type(), request.halfDay());
		if (!validation.ok()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, validation.errors().get(0));
		}
		ActualLeave row = new ActualLeave();
		row.setUserId(userId);
		store.applyActual(row, request);
		actuals.save(row);
		return mapper.toActual(row);
	}

	@Transactional
	public ActualLeaveDto update(String username, Long id, ActualLeaveRequest request) {
		Long userId = store.userId(username);
		ActualLeave row = actuals.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Leave not found"));
		LeaveValidationDto validation = calc.validateActual(
				store.document(userId), String.valueOf(id), request.date(), request.type(), request.halfDay());
		if (!validation.ok()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, validation.errors().get(0));
		}
		store.applyActual(row, request);
		actuals.save(row);
		return mapper.toActual(row);
	}

	@Transactional
	public void delete(String username, Long id) {
		Long userId = store.userId(username);
		ActualLeave row = actuals.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Leave not found"));
		actuals.delete(row);
	}
}

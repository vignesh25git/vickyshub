package com.vickyshub.leave.planned;

import com.vickyshub.exception.ApiException;
import com.vickyshub.leave.actual.ActualLeaveRepository;
import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.common.LeaveMapper;
import com.vickyshub.leave.common.LeaveStore;
import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveValidationDto;
import com.vickyshub.leave.document.LeaveDocumentDto;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlannedLeaveService {

	private final LeaveStore store;
	private final PlannedLeaveRepository planned;
	private final ActualLeaveRepository actuals;
	private final LeaveMapper mapper;
	private final LeaveCalc calc;

	public PlannedLeaveService(
			LeaveStore store,
			PlannedLeaveRepository planned,
			ActualLeaveRepository actuals,
			LeaveMapper mapper,
			LeaveCalc calc) {
		this.store = store;
		this.planned = planned;
		this.actuals = actuals;
		this.mapper = mapper;
		this.calc = calc;
	}

	public List<PlannedLeaveDto> list(String username) {
		return store.document(username).plannedLeaves();
	}

	public LeaveValidationDto validate(String username, String id, PlannedLeaveRequest request) {
		return calc.validatePlanned(
				store.document(username), id, request.startDate(), request.endDate(), request.type(), request.status(), request.halfDay());
	}

	@Transactional
	public PlannedLeaveDto create(String username, PlannedLeaveRequest request) {
		Long userId = store.userId(username);
		LeaveValidationDto validation = calc.validatePlanned(
				store.document(userId), null, request.startDate(), request.endDate(), request.type(), request.status(), request.halfDay());
		if (!validation.ok()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, validation.errors().get(0));
		}
		PlannedLeave row = new PlannedLeave();
		row.setUserId(userId);
		store.applyPlanned(row, request);
		planned.save(row);
		return mapper.toPlanned(row, validation.analysis() == null ? 0 : validation.analysis().chargeable());
	}

	@Transactional
	public PlannedLeaveDto update(String username, Long id, PlannedLeaveRequest request) {
		Long userId = store.userId(username);
		PlannedLeave row = planned.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Planned leave not found"));
		LeaveValidationDto validation = calc.validatePlanned(
				store.document(userId), String.valueOf(id), request.startDate(), request.endDate(), request.type(), request.status(),
				request.halfDay());
		if (!validation.ok()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, validation.errors().get(0));
		}
		String previous = row.getStatus();
		store.applyPlanned(row, request);
		if ("Taken".equals(previous) && !"Taken".equals(row.getStatus())) {
			actuals.deleteByUserIdAndFromPlanId(userId, id);
		}
		planned.save(row);
		return mapper.toPlanned(row, validation.analysis() == null ? 0 : validation.analysis().chargeable());
	}

	@Transactional
	public void delete(String username, Long id) {
		Long userId = store.userId(username);
		PlannedLeave row = planned.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Planned leave not found"));
		actuals.deleteByUserIdAndFromPlanId(userId, id);
		planned.delete(row);
	}

	@Transactional
	public LeaveDocumentDto markTaken(String username, Long id) {
		Long userId = store.userId(username);
		PlannedLeave row = planned.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Planned leave not found"));
		if ("Taken".equals(row.getStatus())) {
			return store.document(userId);
		}
		LeaveDocumentDto data = store.document(userId);
		var analysis = calc.analyzeDateRange(row.getStartDate().toString(), row.getEndDate().toString(), data, row.isHalfDay());
		if (analysis.chargeable() <= 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "No working days to take in this plan.");
		}
		actuals.deleteByUserIdAndFromPlanId(userId, id);
		LeaveBalancesDto balances = calc.balances(store.document(userId), store.today(), null);
		double available = switch (row.getType()) {
			case "CL" -> balances.CL().available();
			case "EL" -> balances.EL().available();
			case "SL" -> balances.SL().available();
			default -> 0;
		};
		if (LeaveCalc.roundHalf(available - analysis.chargeable()) < -1e-9) {
			throw new ApiException(HttpStatus.BAD_REQUEST,
					"Insufficient " + row.getType() + " balance (available " + available + ", need " + analysis.chargeable() + ").");
		}
		String reason = row.getReason() == null || row.getReason().isBlank() ? "From planned leave" : row.getReason();
		if (row.isHalfDay() && row.getStartDate().equals(row.getEndDate()) && analysis.chargeable() == 0.5) {
			store.saveActualDay(userId, row.getStartDate(), row.getType(), true, reason, id);
		} else {
			for (String iso : analysis.workingDates()) {
				store.saveActualDay(userId, LocalDate.parse(iso), row.getType(), false, reason, id);
			}
		}
		row.setStatus("Taken");
		planned.save(row);
		return store.document(userId);
	}

	@Transactional
	public LeaveDocumentDto markNotTaken(String username, Long id) {
		Long userId = store.userId(username);
		PlannedLeave row = planned.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Planned leave not found"));
		actuals.deleteByUserIdAndFromPlanId(userId, id);
		row.setStatus("Not Taken");
		planned.save(row);
		return store.document(userId);
	}
}

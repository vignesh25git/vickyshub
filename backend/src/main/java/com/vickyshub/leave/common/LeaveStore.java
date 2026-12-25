package com.vickyshub.leave.common;

import com.vickyshub.exception.ApiException;
import com.vickyshub.leave.actual.ActualLeave;
import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.actual.ActualLeaveRepository;
import com.vickyshub.leave.actual.ActualLeaveRequest;
import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.holiday.Holiday;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.holiday.HolidayRepository;
import com.vickyshub.leave.holiday.HolidayRequest;
import com.vickyshub.leave.note.DayNote;
import com.vickyshub.leave.note.DayNoteRepository;
import com.vickyshub.leave.planned.PlannedLeave;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import com.vickyshub.leave.planned.PlannedLeaveRepository;
import com.vickyshub.leave.planned.PlannedLeaveRequest;
import com.vickyshub.leave.setting.LeaveOpeningBalancesDto;
import com.vickyshub.leave.setting.Setting;
import com.vickyshub.leave.setting.SettingRepository;
import com.vickyshub.leave.setting.SettingsDto;
import com.vickyshub.service.UserService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class LeaveStore {

	private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

	private final UserService users;
	private final SettingRepository settings;
	private final HolidayRepository holidays;
	private final PlannedLeaveRepository planned;
	private final ActualLeaveRepository actuals;
	private final DayNoteRepository notes;
	private final LeaveMapper mapper;
	private final LeaveCalc calc;

	public LeaveStore(
			UserService users,
			SettingRepository settings,
			HolidayRepository holidays,
			PlannedLeaveRepository planned,
			ActualLeaveRepository actuals,
			DayNoteRepository notes,
			LeaveMapper mapper,
			LeaveCalc calc) {
		this.users = users;
		this.settings = settings;
		this.holidays = holidays;
		this.planned = planned;
		this.actuals = actuals;
		this.notes = notes;
		this.mapper = mapper;
		this.calc = calc;
	}

	public Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	public LocalDate today() {
		return LocalDate.now(ZONE);
	}

	public LeaveDocumentDto document(Long userId) {
		Setting setting = settings.findById(userId).orElseGet(() -> settings.save(defaults(userId)));
		SettingsDto settingsDto = mapper.toSettings(setting);
		List<HolidayDto> holidayDtos = holidays.findByUserIdOrderByHolidayDateAsc(userId).stream().map(mapper::toHoliday).toList();
		List<ActualLeaveDto> actualDtos = actuals.findByUserIdOrderByLeaveDateAscIdAsc(userId).stream().map(mapper::toActual).toList();
		Map<String, String> dayNotes = new LinkedHashMap<>();
		notes.findByUserIdOrderByNoteDateAsc(userId).forEach(note -> dayNotes.put(note.getNoteDate().toString(), note.getNote()));
		LeaveDocumentDto partial = new LeaveDocumentDto(settingsDto, holidayDtos, List.of(), actualDtos, dayNotes, false);
		List<PlannedLeaveDto> plannedDtos = planned.findByUserIdOrderByStartDateAscIdAsc(userId).stream()
				.map(row -> mapper.toPlanned(row, calc.analyzeDateRange(
						row.getStartDate().toString(), row.getEndDate().toString(), partial, row.isHalfDay()).chargeable()))
				.toList();
		boolean empty = holidayDtos.isEmpty() && plannedDtos.isEmpty() && actualDtos.isEmpty() && dayNotes.isEmpty();
		return new LeaveDocumentDto(settingsDto, holidayDtos, plannedDtos, actualDtos, dayNotes, empty);
	}

	public LeaveDocumentDto document(String username) {
		return document(userId(username));
	}

	public boolean hasRows(Long userId) {
		return settings.existsById(userId)
				|| holidays.countByUserId(userId) > 0
				|| planned.countByUserId(userId) > 0
				|| actuals.countByUserId(userId) > 0
				|| notes.countByUserId(userId) > 0;
	}

	public void applyPlanned(PlannedLeave row, PlannedLeaveRequest request) {
		row.setStartDate(LocalDate.parse(request.startDate()));
		row.setEndDate(LocalDate.parse(request.endDate()));
		row.setType(requireType(request.type()));
		row.setStatus(request.status() == null || request.status().isBlank() ? "Planned" : request.status());
		row.setHalfDay(request.halfDay());
		row.setReason(request.reason() == null ? "" : request.reason().trim());
	}

	public void applyActual(ActualLeave row, ActualLeaveRequest request) {
		row.setLeaveDate(LocalDate.parse(request.date()));
		row.setType(requireType(request.type()));
		row.setHalfDay(request.halfDay());
		row.setReason(request.reason() == null ? "" : request.reason().trim());
	}

	public void applyHoliday(Holiday row, HolidayRequest request) {
		row.setName(request.name().trim());
		row.setHolidayDate(LocalDate.parse(request.date()));
		row.setType(request.type() == null || request.type().isBlank() ? "Festival" : request.type());
	}

	public void applySettings(Setting row, SettingsDto request) {
		row.setYear(request.year() <= 0 ? today().getYear() : request.year());
		row.setClAllocation(mapper.dec(request.clAllocation()));
		row.setElAccrual(mapper.dec(request.elAccrual()));
		row.setSlAccrual(mapper.dec(request.slAccrual()));
		row.setSlMax(mapper.dec(request.slMax() <= 0 ? 18 : request.slMax()));
		row.setCarryForward(request.carryForward());
		LeaveOpeningBalancesDto opening = request.openingBalances();
		double elCarry = opening == null ? request.elBroughtForward() : opening.elCarry();
		row.setElBroughtForward(mapper.dec(elCarry));
		row.setWeekends(mapper.joinWeekends(request.weekends()));
		row.setTheme(request.theme() == null || request.theme().isBlank() ? "light" : request.theme());
		Map<String, String> colors = request.colors() == null ? Map.of() : request.colors();
		row.setColorHoliday(colors.getOrDefault("holiday", "#15803d"));
		row.setColorPlanned(colors.getOrDefault("planned", "#2563eb"));
		row.setColorActual(colors.getOrDefault("actual", "#7c3aed"));
		LocalDate asOf = opening == null || opening.asOf() == null || opening.asOf().isBlank()
				? LocalDate.of(row.getYear(), 1, 1)
				: LocalDate.parse(opening.asOf());
		row.setOpeningAsOf(asOf);
		row.setClAvailable(mapper.dec(opening == null ? request.clAllocation() : opening.clAvailable()));
		row.setElCarry(mapper.dec(elCarry));
		row.setElYear(mapper.dec(opening == null ? 0 : opening.elYear()));
		row.setSlAvailable(mapper.dec(opening == null ? 0 : opening.slAvailable()));
		row.setSlAsOf(opening == null || opening.slAsOf() == null || opening.slAsOf().isBlank() ? asOf : LocalDate.parse(opening.slAsOf()));
	}

	public Setting defaults(Long userId) {
		LocalDate today = today();
		Setting row = new Setting();
		row.setUserId(userId);
		row.setYear(today.getYear());
		row.setClAllocation(BigDecimal.valueOf(5));
		row.setElAccrual(BigDecimal.valueOf(1.5));
		row.setSlAccrual(BigDecimal.valueOf(0.5));
		row.setSlMax(BigDecimal.valueOf(18));
		row.setCarryForward(true);
		row.setElBroughtForward(BigDecimal.ZERO);
		row.setWeekends("0,6");
		row.setTheme("light");
		row.setColorHoliday("#15803d");
		row.setColorPlanned("#2563eb");
		row.setColorActual("#7c3aed");
		row.setOpeningAsOf(today.withDayOfMonth(1));
		row.setClAvailable(BigDecimal.ZERO);
		row.setElCarry(BigDecimal.ZERO);
		row.setElYear(BigDecimal.ZERO);
		row.setSlAvailable(BigDecimal.ZERO);
		row.setSlAsOf(today);
		return row;
	}

	public void saveActualDay(Long userId, LocalDate date, String type, boolean halfDay, String reason, Long planId) {
		actuals.findByUserIdAndLeaveDate(userId, date).ifPresent(existing -> {
			throw new ApiException(HttpStatus.BAD_REQUEST, "An actual leave already exists on " + date + ".");
		});
		ActualLeave row = new ActualLeave();
		row.setUserId(userId);
		row.setLeaveDate(date);
		row.setType(type);
		row.setHalfDay(halfDay);
		row.setReason(reason);
		row.setFromPlanId(planId);
		actuals.save(row);
	}

	public void clearUser(Long userId) {
		actuals.deleteByUserId(userId);
		planned.deleteByUserId(userId);
		holidays.deleteByUserId(userId);
		notes.deleteByUserId(userId);
		settings.deleteById(userId);
	}

	public String requireType(String type) {
		if (!List.of("CL", "EL", "SL").contains(type)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid leave type.");
		}
		return type;
	}

	public DayNote note(Long userId, LocalDate date, String text) {
		var existing = notes.findByUserIdAndNoteDate(userId, date);
		if (text.isEmpty()) {
			existing.ifPresent(notes::delete);
			return null;
		}
		DayNote row = existing.orElseGet(DayNote::new);
		row.setUserId(userId);
		row.setNoteDate(date);
		row.setNote(text);
		return notes.save(row);
	}
}

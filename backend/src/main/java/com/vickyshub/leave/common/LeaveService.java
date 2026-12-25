package com.vickyshub.leave.common;

import com.vickyshub.exception.ApiException;
import com.vickyshub.leave.actual.ActualLeave;
import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.actual.ActualLeaveRepository;
import com.vickyshub.leave.actual.ActualLeaveRequest;
import com.vickyshub.leave.backup.LeaveBackupRequest;
import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.dashboard.LeaveBalancesDto;
import com.vickyshub.leave.dashboard.LeaveDashboardDto;
import com.vickyshub.leave.dashboard.LeaveValidationDto;
import com.vickyshub.leave.document.LeaveDocumentDto;
import com.vickyshub.leave.holiday.Holiday;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.holiday.HolidayImportRequest;
import com.vickyshub.leave.holiday.HolidayRepository;
import com.vickyshub.leave.holiday.HolidayRequest;
import com.vickyshub.leave.note.DayNote;
import com.vickyshub.leave.note.DayNoteRepository;
import com.vickyshub.leave.planned.PlannedLeave;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import com.vickyshub.leave.planned.PlannedLeaveRepository;
import com.vickyshub.leave.planned.PlannedLeaveRequest;
import com.vickyshub.leave.report.LeaveReportsDto;
import com.vickyshub.leave.setting.LeaveOpeningBalancesDto;
import com.vickyshub.service.UserService;
import com.vickyshub.leave.setting.Setting;
import com.vickyshub.leave.setting.SettingRepository;
import com.vickyshub.leave.setting.SettingsDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveService {

	private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

	private final UserService users;
	private final SettingRepository settings;
	private final HolidayRepository holidays;
	private final PlannedLeaveRepository planned;
	private final ActualLeaveRepository actuals;
	private final DayNoteRepository notes;
	private final LeaveMapper mapper;
	private final LeaveCalc calc;

	public LeaveService(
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

	public LeaveDocumentDto document(String username) {
		return document(userId(username));
	}

	public LeaveDashboardDto dashboard(String username) {
		LeaveDocumentDto document = document(username);
		LocalDate today = today();
		return new LeaveDashboardDto(
				document,
				calc.balances(document, today, null),
				calc.planningSnapshot(document, today),
				calc.takenByType(document, document.settings().year()),
				calc.forecast(document, 8, today),
				calc.yearEndElCarry(document, document.settings().year()),
				document.empty());
	}

	public LeaveBalancesDto balances(String username) {
		return calc.balances(document(username), today(), null);
	}

	public List<PlannedLeaveDto> planned(String username) {
		return document(username).plannedLeaves();
	}

	public List<ActualLeaveDto> actual(String username) {
		return document(username).actualLeaves();
	}

	public List<HolidayDto> holidays(String username) {
		return document(username).holidays();
	}

	public SettingsDto settings(String username) {
		return document(username).settings();
	}

	public LeaveReportsDto reports(String username, Integer year) {
		LeaveDocumentDto document = document(username);
		int reportYear = year == null ? document.settings().year() : year;
		List<LeaveReportsDto.MonthUsage> monthly = new ArrayList<>();
		for (int month = 1; month <= 12; month++) {
			String prefix = reportYear + "-" + String.format("%02d", month);
			double cl = 0;
			double el = 0;
			double sl = 0;
			for (ActualLeaveDto leave : document.actualLeaves()) {
				if (leave.date() == null || !leave.date().startsWith(prefix)) {
					continue;
				}
				double days = leave.halfDay() ? 0.5 : 1;
				if ("CL".equals(leave.type())) {
					cl = LeaveCalc.roundHalf(cl + days);
				} else if ("EL".equals(leave.type())) {
					el = LeaveCalc.roundHalf(el + days);
				} else if ("SL".equals(leave.type())) {
					sl = LeaveCalc.roundHalf(sl + days);
				}
			}
			monthly.add(new LeaveReportsDto.MonthUsage(month, cl, el, sl));
		}
		LocalDate today = today();
		return new LeaveReportsDto(
				reportYear,
				calc.balances(document, today, null),
				monthly,
				calc.forecast(document, 5, today),
				calc.forecast(document, 8, today));
	}

	public LeaveValidationDto validatePlanned(String username, String id, PlannedLeaveRequest request) {
		return calc.validatePlanned(
				document(username), id, request.startDate(), request.endDate(), request.type(), request.status(), request.halfDay());
	}

	public LeaveValidationDto validateActual(String username, String id, ActualLeaveRequest request) {
		return calc.validateActual(document(username), id, request.date(), request.type(), request.halfDay());
	}

	@Transactional
	public PlannedLeaveDto createPlanned(String username, PlannedLeaveRequest request) {
		Long userId = userId(username);
		LeaveValidationDto validation = calc.validatePlanned(
				document(userId), null, request.startDate(), request.endDate(), request.type(), request.status(), request.halfDay());
		if (!validation.ok()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, validation.errors().get(0));
		}
		PlannedLeave row = new PlannedLeave();
		row.setUserId(userId);
		applyPlanned(row, request);
		planned.save(row);
		return mapper.toPlanned(row, validation.analysis() == null ? 0 : validation.analysis().chargeable());
	}

	@Transactional
	public PlannedLeaveDto updatePlanned(String username, Long id, PlannedLeaveRequest request) {
		Long userId = userId(username);
		PlannedLeave row = planned.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Planned leave not found"));
		LeaveValidationDto validation = calc.validatePlanned(
				document(userId), String.valueOf(id), request.startDate(), request.endDate(), request.type(), request.status(),
				request.halfDay());
		if (!validation.ok()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, validation.errors().get(0));
		}
		String previous = row.getStatus();
		applyPlanned(row, request);
		if ("Taken".equals(previous) && !"Taken".equals(row.getStatus())) {
			actuals.deleteByUserIdAndFromPlanId(userId, id);
		}
		planned.save(row);
		return mapper.toPlanned(row, validation.analysis() == null ? 0 : validation.analysis().chargeable());
	}

	@Transactional
	public void deletePlanned(String username, Long id) {
		Long userId = userId(username);
		PlannedLeave row = planned.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Planned leave not found"));
		actuals.deleteByUserIdAndFromPlanId(userId, id);
		planned.delete(row);
	}

	@Transactional
	public LeaveDocumentDto markTaken(String username, Long id) {
		Long userId = userId(username);
		PlannedLeave row = planned.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Planned leave not found"));
		if ("Taken".equals(row.getStatus())) {
			return document(userId);
		}
		LeaveDocumentDto data = document(userId);
		var analysis = calc.analyzeDateRange(row.getStartDate().toString(), row.getEndDate().toString(), data, row.isHalfDay());
		if (analysis.chargeable() <= 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "No working days to take in this plan.");
		}
		actuals.deleteByUserIdAndFromPlanId(userId, id);
		LeaveBalancesDto balances = calc.balances(document(userId), today(), null);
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
			saveActualDay(userId, row.getStartDate(), row.getType(), true, reason, id);
		} else {
			for (String iso : analysis.workingDates()) {
				saveActualDay(userId, LocalDate.parse(iso), row.getType(), false, reason, id);
			}
		}
		row.setStatus("Taken");
		planned.save(row);
		return document(userId);
	}

	@Transactional
	public LeaveDocumentDto markNotTaken(String username, Long id) {
		Long userId = userId(username);
		PlannedLeave row = planned.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Planned leave not found"));
		actuals.deleteByUserIdAndFromPlanId(userId, id);
		row.setStatus("Not Taken");
		planned.save(row);
		return document(userId);
	}

	@Transactional
	public ActualLeaveDto createActual(String username, ActualLeaveRequest request) {
		Long userId = userId(username);
		LeaveValidationDto validation = calc.validateActual(document(userId), null, request.date(), request.type(), request.halfDay());
		if (!validation.ok()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, validation.errors().get(0));
		}
		ActualLeave row = new ActualLeave();
		row.setUserId(userId);
		applyActual(row, request);
		actuals.save(row);
		return mapper.toActual(row);
	}

	@Transactional
	public ActualLeaveDto updateActual(String username, Long id, ActualLeaveRequest request) {
		Long userId = userId(username);
		ActualLeave row = actuals.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Leave not found"));
		LeaveValidationDto validation = calc.validateActual(
				document(userId), String.valueOf(id), request.date(), request.type(), request.halfDay());
		if (!validation.ok()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, validation.errors().get(0));
		}
		applyActual(row, request);
		actuals.save(row);
		return mapper.toActual(row);
	}

	@Transactional
	public void deleteActual(String username, Long id) {
		Long userId = userId(username);
		ActualLeave row = actuals.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Leave not found"));
		actuals.delete(row);
	}

	@Transactional
	public HolidayDto createHoliday(String username, HolidayRequest request) {
		Long userId = userId(username);
		if (holidays.findByUserIdAndHolidayDate(userId, LocalDate.parse(request.date())).isPresent()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "A holiday already exists on this date.");
		}
		Holiday row = new Holiday();
		row.setUserId(userId);
		applyHoliday(row, request);
		holidays.save(row);
		return mapper.toHoliday(row);
	}

	@Transactional
	public HolidayDto updateHoliday(String username, Long id, HolidayRequest request) {
		Long userId = userId(username);
		Holiday row = holidays.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Holiday not found"));
		holidays.findByUserIdAndHolidayDate(userId, LocalDate.parse(request.date()))
				.filter(other -> !other.getId().equals(id))
				.ifPresent(other -> {
					throw new ApiException(HttpStatus.BAD_REQUEST, "A holiday already exists on this date.");
				});
		applyHoliday(row, request);
		holidays.save(row);
		return mapper.toHoliday(row);
	}

	@Transactional
	public void deleteHoliday(String username, Long id) {
		Long userId = userId(username);
		Holiday row = holidays.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Holiday not found"));
		holidays.delete(row);
	}

	@Transactional
	public List<HolidayDto> importHolidays(String username, HolidayImportRequest request) {
		Long userId = userId(username);
		String mode = request.mode() == null ? "merge" : request.mode().trim().toLowerCase();
		if ("replace".equals(mode)) {
			holidays.deleteByUserId(userId);
		} else if (!"merge".equals(mode)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Import mode must be merge or replace.");
		}
		if (request.holidays() != null) {
			for (HolidayRequest item : request.holidays()) {
				if (item.date() == null || item.name() == null || item.name().isBlank()) {
					continue;
				}
				LocalDate date = LocalDate.parse(item.date());
				if (holidays.findByUserIdAndHolidayDate(userId, date).isPresent()) {
					continue;
				}
				Holiday row = new Holiday();
				row.setUserId(userId);
				applyHoliday(row, item);
				holidays.save(row);
			}
		}
		return holidays.findByUserIdOrderByHolidayDateAsc(userId).stream().map(mapper::toHoliday).toList();
	}

	@Transactional
	public SettingsDto saveSettings(String username, SettingsDto request) {
		Long userId = userId(username);
		Setting row = settings.findById(userId).orElseGet(() -> defaults(userId));
		applySettings(row, request);
		settings.save(row);
		return mapper.toSettings(row);
	}

	@Transactional
	public void saveNote(String username, String date, String note) {
		Long userId = userId(username);
		LocalDate noteDate = LocalDate.parse(date);
		String text = note == null ? "" : note.trim();
		var existing = notes.findByUserIdAndNoteDate(userId, noteDate);
		if (text.isEmpty()) {
			existing.ifPresent(notes::delete);
			return;
		}
		DayNote row = existing.orElseGet(DayNote::new);
		row.setUserId(userId);
		row.setNoteDate(noteDate);
		row.setNote(text);
		notes.save(row);
	}

	@Transactional
	public LeaveDocumentDto replaceFromBackup(String username, LeaveBackupRequest request) {
		Long userId = userId(username);
		clearUser(userId);
		Setting setting = defaults(userId);
		if (request.settings() != null) {
			applySettings(setting, request.settings());
		}
		settings.save(setting);
		Map<String, Long> planIds = new LinkedHashMap<>();
		if (request.holidays() != null) {
			for (HolidayDto item : request.holidays()) {
				if (item.date() == null || item.name() == null) {
					continue;
				}
				Holiday row = new Holiday();
				row.setUserId(userId);
				row.setName(item.name().trim());
				row.setHolidayDate(LocalDate.parse(item.date().substring(0, 10)));
				row.setType(item.type() == null || item.type().isBlank() ? "Festival" : item.type());
				holidays.save(row);
			}
		}
		if (request.plannedLeaves() != null) {
			for (PlannedLeaveDto item : request.plannedLeaves()) {
				PlannedLeave row = new PlannedLeave();
				row.setUserId(userId);
				row.setStartDate(LocalDate.parse(item.startDate().substring(0, 10)));
				row.setEndDate(LocalDate.parse(item.endDate().substring(0, 10)));
				row.setType(item.type());
				row.setStatus(item.status() == null ? "Planned" : item.status());
				row.setHalfDay(item.halfDay());
				row.setReason(item.reason() == null ? "" : item.reason());
				planned.save(row);
				if (item.id() != null) {
					planIds.put(item.id(), row.getId());
				}
			}
		}
		if (request.actualLeaves() != null) {
			for (ActualLeaveDto item : request.actualLeaves()) {
				ActualLeave row = new ActualLeave();
				row.setUserId(userId);
				row.setLeaveDate(LocalDate.parse(item.date().substring(0, 10)));
				row.setType(item.type());
				row.setHalfDay(item.halfDay());
				row.setReason(item.reason() == null ? "" : item.reason());
				if (item.fromPlanId() != null && planIds.containsKey(item.fromPlanId())) {
					row.setFromPlanId(planIds.get(item.fromPlanId()));
				}
				actuals.save(row);
			}
		}
		if (request.dayNotes() != null) {
			request.dayNotes().forEach((date, note) -> {
				if (date == null || note == null || note.isBlank()) {
					return;
				}
				DayNote row = new DayNote();
				row.setUserId(userId);
				row.setNoteDate(LocalDate.parse(date.substring(0, 10)));
				row.setNote(note.trim());
				notes.save(row);
			});
		}
		return document(userId);
	}

	@Transactional
	public LeaveDocumentDto reset(String username) {
		Long userId = userId(username);
		clearUser(userId);
		settings.save(defaults(userId));
		return document(userId);
	}

	public boolean hasRows(Long userId) {
		return settings.existsById(userId)
				|| holidays.countByUserId(userId) > 0
				|| planned.countByUserId(userId) > 0
				|| actuals.countByUserId(userId) > 0
				|| notes.countByUserId(userId) > 0;
	}

	private LeaveDocumentDto document(Long userId) {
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

	private void applyPlanned(PlannedLeave row, PlannedLeaveRequest request) {
		row.setStartDate(LocalDate.parse(request.startDate()));
		row.setEndDate(LocalDate.parse(request.endDate()));
		row.setType(requireType(request.type()));
		row.setStatus(request.status() == null || request.status().isBlank() ? "Planned" : request.status());
		row.setHalfDay(request.halfDay());
		row.setReason(request.reason() == null ? "" : request.reason().trim());
	}

	private void applyActual(ActualLeave row, ActualLeaveRequest request) {
		row.setLeaveDate(LocalDate.parse(request.date()));
		row.setType(requireType(request.type()));
		row.setHalfDay(request.halfDay());
		row.setReason(request.reason() == null ? "" : request.reason().trim());
	}

	private void applyHoliday(Holiday row, HolidayRequest request) {
		row.setName(request.name().trim());
		row.setHolidayDate(LocalDate.parse(request.date()));
		row.setType(request.type() == null || request.type().isBlank() ? "Festival" : request.type());
	}

	private void applySettings(Setting row, SettingsDto request) {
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

	private Setting defaults(Long userId) {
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

	private void saveActualDay(Long userId, LocalDate date, String type, boolean halfDay, String reason, Long planId) {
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

	private void clearUser(Long userId) {
		actuals.deleteByUserId(userId);
		planned.deleteByUserId(userId);
		holidays.deleteByUserId(userId);
		notes.deleteByUserId(userId);
		settings.deleteById(userId);
	}

	private String requireType(String type) {
		if (!List.of("CL", "EL", "SL").contains(type)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid leave type.");
		}
		return type;
	}

	private Long userId(String username) {
		return users.requireByUsername(username).getId();
	}

	private LocalDate today() {
		return LocalDate.now(ZONE);
	}
}

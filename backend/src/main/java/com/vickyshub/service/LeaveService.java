package com.vickyshub.service;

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

import com.vickyshub.dto.LeaveActualDto;
import com.vickyshub.dto.LeaveActualRequest;
import com.vickyshub.dto.LeaveBackupRequest;
import com.vickyshub.dto.LeaveBalancesDto;
import com.vickyshub.dto.LeaveDashboardDto;
import com.vickyshub.dto.LeaveDocumentDto;
import com.vickyshub.dto.LeaveHolidayDto;
import com.vickyshub.dto.LeaveHolidayImportRequest;
import com.vickyshub.dto.LeaveHolidayRequest;
import com.vickyshub.dto.LeaveOpeningBalancesDto;
import com.vickyshub.dto.LeavePlannedDto;
import com.vickyshub.dto.LeavePlannedRequest;
import com.vickyshub.dto.LeaveReportsDto;
import com.vickyshub.dto.LeaveSettingsDto;
import com.vickyshub.dto.LeaveValidationDto;
import com.vickyshub.entity.LeaveActual;
import com.vickyshub.entity.LeaveDayNote;
import com.vickyshub.entity.LeaveHoliday;
import com.vickyshub.entity.LeavePlanned;
import com.vickyshub.entity.LeaveSetting;
import com.vickyshub.exception.ApiException;
import com.vickyshub.mapper.LeaveMapper;
import com.vickyshub.repository.LeaveActualRepository;
import com.vickyshub.repository.LeaveDayNoteRepository;
import com.vickyshub.repository.LeaveHolidayRepository;
import com.vickyshub.repository.LeavePlannedRepository;
import com.vickyshub.repository.LeaveSettingRepository;

@Service
public class LeaveService {

	private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

	private final UserService users;
	private final LeaveSettingRepository settings;
	private final LeaveHolidayRepository holidays;
	private final LeavePlannedRepository planned;
	private final LeaveActualRepository actuals;
	private final LeaveDayNoteRepository notes;
	private final LeaveMapper mapper;
	private final LeaveCalc calc;

	public LeaveService(
			UserService users,
			LeaveSettingRepository settings,
			LeaveHolidayRepository holidays,
			LeavePlannedRepository planned,
			LeaveActualRepository actuals,
			LeaveDayNoteRepository notes,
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

	public List<LeavePlannedDto> planned(String username) {
		return document(username).plannedLeaves();
	}

	public List<LeaveActualDto> actual(String username) {
		return document(username).actualLeaves();
	}

	public List<LeaveHolidayDto> holidays(String username) {
		return document(username).holidays();
	}

	public LeaveSettingsDto settings(String username) {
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
			for (LeaveActualDto leave : document.actualLeaves()) {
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

	public LeaveValidationDto validatePlanned(String username, String id, LeavePlannedRequest request) {
		return calc.validatePlanned(
				document(username), id, request.startDate(), request.endDate(), request.type(), request.status(), request.halfDay());
	}

	public LeaveValidationDto validateActual(String username, String id, LeaveActualRequest request) {
		return calc.validateActual(document(username), id, request.date(), request.type(), request.halfDay());
	}

	@Transactional
	public LeavePlannedDto createPlanned(String username, LeavePlannedRequest request) {
		Long userId = userId(username);
		LeaveValidationDto validation = calc.validatePlanned(
				document(userId), null, request.startDate(), request.endDate(), request.type(), request.status(), request.halfDay());
		if (!validation.ok()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, validation.errors().get(0));
		}
		LeavePlanned row = new LeavePlanned();
		row.setUserId(userId);
		applyPlanned(row, request);
		planned.save(row);
		return mapper.toPlanned(row, validation.analysis() == null ? 0 : validation.analysis().chargeable());
	}

	@Transactional
	public LeavePlannedDto updatePlanned(String username, Long id, LeavePlannedRequest request) {
		Long userId = userId(username);
		LeavePlanned row = planned.findByIdAndUserId(id, userId)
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
		LeavePlanned row = planned.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Planned leave not found"));
		actuals.deleteByUserIdAndFromPlanId(userId, id);
		planned.delete(row);
	}

	@Transactional
	public LeaveDocumentDto markTaken(String username, Long id) {
		Long userId = userId(username);
		LeavePlanned row = planned.findByIdAndUserId(id, userId)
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
		LeavePlanned row = planned.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Planned leave not found"));
		actuals.deleteByUserIdAndFromPlanId(userId, id);
		row.setStatus("Not Taken");
		planned.save(row);
		return document(userId);
	}

	@Transactional
	public LeaveActualDto createActual(String username, LeaveActualRequest request) {
		Long userId = userId(username);
		LeaveValidationDto validation = calc.validateActual(document(userId), null, request.date(), request.type(), request.halfDay());
		if (!validation.ok()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, validation.errors().get(0));
		}
		LeaveActual row = new LeaveActual();
		row.setUserId(userId);
		applyActual(row, request);
		actuals.save(row);
		return mapper.toActual(row);
	}

	@Transactional
	public LeaveActualDto updateActual(String username, Long id, LeaveActualRequest request) {
		Long userId = userId(username);
		LeaveActual row = actuals.findByIdAndUserId(id, userId)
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
		LeaveActual row = actuals.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Leave not found"));
		actuals.delete(row);
	}

	@Transactional
	public LeaveHolidayDto createHoliday(String username, LeaveHolidayRequest request) {
		Long userId = userId(username);
		if (holidays.findByUserIdAndHolidayDate(userId, LocalDate.parse(request.date())).isPresent()) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "A holiday already exists on this date.");
		}
		LeaveHoliday row = new LeaveHoliday();
		row.setUserId(userId);
		applyHoliday(row, request);
		holidays.save(row);
		return mapper.toHoliday(row);
	}

	@Transactional
	public LeaveHolidayDto updateHoliday(String username, Long id, LeaveHolidayRequest request) {
		Long userId = userId(username);
		LeaveHoliday row = holidays.findByIdAndUserId(id, userId)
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
		LeaveHoliday row = holidays.findByIdAndUserId(id, userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Holiday not found"));
		holidays.delete(row);
	}

	@Transactional
	public List<LeaveHolidayDto> importHolidays(String username, LeaveHolidayImportRequest request) {
		Long userId = userId(username);
		String mode = request.mode() == null ? "merge" : request.mode().trim().toLowerCase();
		if ("replace".equals(mode)) {
			holidays.deleteByUserId(userId);
		} else if (!"merge".equals(mode)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Import mode must be merge or replace.");
		}
		if (request.holidays() != null) {
			for (LeaveHolidayRequest item : request.holidays()) {
				if (item.date() == null || item.name() == null || item.name().isBlank()) {
					continue;
				}
				LocalDate date = LocalDate.parse(item.date());
				if (holidays.findByUserIdAndHolidayDate(userId, date).isPresent()) {
					continue;
				}
				LeaveHoliday row = new LeaveHoliday();
				row.setUserId(userId);
				applyHoliday(row, item);
				holidays.save(row);
			}
		}
		return holidays.findByUserIdOrderByHolidayDateAsc(userId).stream().map(mapper::toHoliday).toList();
	}

	@Transactional
	public LeaveSettingsDto saveSettings(String username, LeaveSettingsDto request) {
		Long userId = userId(username);
		LeaveSetting row = settings.findById(userId).orElseGet(() -> defaults(userId));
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
		LeaveDayNote row = existing.orElseGet(LeaveDayNote::new);
		row.setUserId(userId);
		row.setNoteDate(noteDate);
		row.setNote(text);
		notes.save(row);
	}

	@Transactional
	public LeaveDocumentDto replaceFromBackup(String username, LeaveBackupRequest request) {
		Long userId = userId(username);
		clearUser(userId);
		LeaveSetting setting = defaults(userId);
		if (request.settings() != null) {
			applySettings(setting, request.settings());
		}
		settings.save(setting);
		Map<String, Long> planIds = new LinkedHashMap<>();
		if (request.holidays() != null) {
			for (LeaveHolidayDto item : request.holidays()) {
				if (item.date() == null || item.name() == null) {
					continue;
				}
				LeaveHoliday row = new LeaveHoliday();
				row.setUserId(userId);
				row.setName(item.name().trim());
				row.setHolidayDate(LocalDate.parse(item.date().substring(0, 10)));
				row.setType(item.type() == null || item.type().isBlank() ? "Festival" : item.type());
				holidays.save(row);
			}
		}
		if (request.plannedLeaves() != null) {
			for (LeavePlannedDto item : request.plannedLeaves()) {
				LeavePlanned row = new LeavePlanned();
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
			for (LeaveActualDto item : request.actualLeaves()) {
				LeaveActual row = new LeaveActual();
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
				LeaveDayNote row = new LeaveDayNote();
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
		LeaveSetting setting = settings.findById(userId).orElseGet(() -> settings.save(defaults(userId)));
		LeaveSettingsDto settingsDto = mapper.toSettings(setting);
		List<LeaveHolidayDto> holidayDtos = holidays.findByUserIdOrderByHolidayDateAsc(userId).stream().map(mapper::toHoliday).toList();
		List<LeaveActualDto> actualDtos = actuals.findByUserIdOrderByLeaveDateAscIdAsc(userId).stream().map(mapper::toActual).toList();
		Map<String, String> dayNotes = new LinkedHashMap<>();
		notes.findByUserIdOrderByNoteDateAsc(userId).forEach(note -> dayNotes.put(note.getNoteDate().toString(), note.getNote()));
		LeaveDocumentDto partial = new LeaveDocumentDto(settingsDto, holidayDtos, List.of(), actualDtos, dayNotes, false);
		List<LeavePlannedDto> plannedDtos = planned.findByUserIdOrderByStartDateAscIdAsc(userId).stream()
				.map(row -> mapper.toPlanned(row, calc.analyzeDateRange(
						row.getStartDate().toString(), row.getEndDate().toString(), partial, row.isHalfDay()).chargeable()))
				.toList();
		boolean empty = holidayDtos.isEmpty() && plannedDtos.isEmpty() && actualDtos.isEmpty() && dayNotes.isEmpty();
		return new LeaveDocumentDto(settingsDto, holidayDtos, plannedDtos, actualDtos, dayNotes, empty);
	}

	private void applyPlanned(LeavePlanned row, LeavePlannedRequest request) {
		row.setStartDate(LocalDate.parse(request.startDate()));
		row.setEndDate(LocalDate.parse(request.endDate()));
		row.setType(requireType(request.type()));
		row.setStatus(request.status() == null || request.status().isBlank() ? "Planned" : request.status());
		row.setHalfDay(request.halfDay());
		row.setReason(request.reason() == null ? "" : request.reason().trim());
	}

	private void applyActual(LeaveActual row, LeaveActualRequest request) {
		row.setLeaveDate(LocalDate.parse(request.date()));
		row.setType(requireType(request.type()));
		row.setHalfDay(request.halfDay());
		row.setReason(request.reason() == null ? "" : request.reason().trim());
	}

	private void applyHoliday(LeaveHoliday row, LeaveHolidayRequest request) {
		row.setName(request.name().trim());
		row.setHolidayDate(LocalDate.parse(request.date()));
		row.setType(request.type() == null || request.type().isBlank() ? "Festival" : request.type());
	}

	private void applySettings(LeaveSetting row, LeaveSettingsDto request) {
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

	private LeaveSetting defaults(Long userId) {
		LocalDate today = today();
		LeaveSetting row = new LeaveSetting();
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
		LeaveActual row = new LeaveActual();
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

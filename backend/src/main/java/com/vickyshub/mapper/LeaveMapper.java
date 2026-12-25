package com.vickyshub.mapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.vickyshub.dto.LeaveActualDto;
import com.vickyshub.dto.LeaveHolidayDto;
import com.vickyshub.dto.LeaveOpeningBalancesDto;
import com.vickyshub.dto.LeavePlannedDto;
import com.vickyshub.dto.LeaveSettingsDto;
import com.vickyshub.entity.LeaveActual;
import com.vickyshub.entity.LeaveHoliday;
import com.vickyshub.entity.LeavePlanned;
import com.vickyshub.entity.LeaveSetting;
import com.vickyshub.service.LeaveCalc;

@Component
public class LeaveMapper {


	public LeaveSettingsDto toSettings(LeaveSetting row) {
		List<Integer> weekends = Arrays.stream(row.getWeekends().split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.map(Integer::valueOf)
				.toList();
		Map<String, String> colors = new LinkedHashMap<>();
		colors.put("holiday", row.getColorHoliday());
		colors.put("planned", row.getColorPlanned());
		colors.put("actual", row.getColorActual());
		return new LeaveSettingsDto(
				row.getYear(),
				num(row.getClAllocation()),
				num(row.getElAccrual()),
				num(row.getSlAccrual()),
				num(row.getSlMax()),
				row.isCarryForward(),
				num(row.getElBroughtForward()),
				weekends,
				row.getTheme(),
				colors,
				new LeaveOpeningBalancesDto(
						row.getOpeningAsOf().toString(),
						num(row.getClAvailable()),
						num(row.getElCarry()),
						num(row.getElYear()),
						num(row.getSlAvailable()),
						row.getSlAsOf().toString()));
	}

	public LeaveHolidayDto toHoliday(LeaveHoliday row) {
		return new LeaveHolidayDto(String.valueOf(row.getId()), row.getName(), row.getHolidayDate().toString(), row.getType());
	}

	public LeavePlannedDto toPlanned(LeavePlanned row, double days) {
		return new LeavePlannedDto(
				String.valueOf(row.getId()),
				row.getStartDate().toString(),
				row.getEndDate().toString(),
				row.getType(),
				row.getStatus(),
				row.isHalfDay(),
				row.getReason() == null ? "" : row.getReason(),
				days);
	}

	public LeaveActualDto toActual(LeaveActual row) {
		return new LeaveActualDto(
				String.valueOf(row.getId()),
				row.getLeaveDate().toString(),
				row.getType(),
				row.isHalfDay(),
				row.getReason() == null ? "" : row.getReason(),
				row.getFromPlanId() == null ? null : String.valueOf(row.getFromPlanId()));
	}

	public List<Integer> weekendsOrDefault(List<Integer> weekends) {
		return weekends == null || weekends.isEmpty() ? List.of(0, 6) : new ArrayList<>(weekends);
	}

	public String joinWeekends(List<Integer> weekends) {
		return String.join(",", weekendsOrDefault(weekends).stream().map(String::valueOf).toList());
	}

	public BigDecimal dec(double value) {
		return BigDecimal.valueOf(LeaveCalc.roundHalf(value));
	}

	private double num(BigDecimal value) {
		return value == null ? 0 : value.doubleValue();
	}
}

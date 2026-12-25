package com.vickyshub.leave.common;

import com.vickyshub.leave.actual.ActualLeave;
import com.vickyshub.leave.actual.ActualLeaveDto;
import com.vickyshub.leave.calc.LeaveCalc;
import com.vickyshub.leave.holiday.Holiday;
import com.vickyshub.leave.holiday.HolidayDto;
import com.vickyshub.leave.planned.PlannedLeave;
import com.vickyshub.leave.planned.PlannedLeaveDto;
import com.vickyshub.leave.setting.LeaveOpeningBalancesDto;
import com.vickyshub.leave.setting.Setting;
import com.vickyshub.leave.setting.SettingsDto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class LeaveMapper {


	public SettingsDto toSettings(Setting row) {
		List<Integer> weekends = Arrays.stream(row.getWeekends().split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.map(Integer::valueOf)
				.toList();
		Map<String, String> colors = new LinkedHashMap<>();
		colors.put("holiday", row.getColorHoliday());
		colors.put("planned", row.getColorPlanned());
		colors.put("actual", row.getColorActual());
		return new SettingsDto(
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

	public HolidayDto toHoliday(Holiday row) {
		return new HolidayDto(String.valueOf(row.getId()), row.getName(), row.getHolidayDate().toString(), row.getType());
	}

	public PlannedLeaveDto toPlanned(PlannedLeave row, double days) {
		return new PlannedLeaveDto(
				String.valueOf(row.getId()),
				row.getStartDate().toString(),
				row.getEndDate().toString(),
				row.getType(),
				row.getStatus(),
				row.isHalfDay(),
				row.getReason() == null ? "" : row.getReason(),
				days);
	}

	public ActualLeaveDto toActual(ActualLeave row) {
		return new ActualLeaveDto(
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

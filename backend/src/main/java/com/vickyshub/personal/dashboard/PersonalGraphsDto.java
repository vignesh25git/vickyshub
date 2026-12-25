package com.vickyshub.personal.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record PersonalGraphsDto(
		String month,
		BigDecimal monthTotal,
		int monthCount,
		BigDecimal yearTotal,
		List<GraphPointDto> monthly,
		List<GraphCategoryDto> categories,
		List<GraphDayDto> daily,
		int peakDay,
		BigDecimal peakValue) {
}

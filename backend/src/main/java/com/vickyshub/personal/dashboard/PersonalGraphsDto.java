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
		BigDecimal peakValue,
		List<GraphCategoryDto> paymentModes,
		BigDecimal yearAverage) {

	public PersonalGraphsDto(
			String month,
			BigDecimal monthTotal,
			int monthCount,
			BigDecimal yearTotal,
			List<GraphPointDto> monthly,
			List<GraphCategoryDto> categories,
			List<GraphDayDto> daily,
			int peakDay,
			BigDecimal peakValue) {
		this(month, monthTotal, monthCount, yearTotal, monthly, categories, daily, peakDay, peakValue, List.of(),
				yearTotal == null ? BigDecimal.ZERO : yearTotal.divide(BigDecimal.valueOf(12), 0, java.math.RoundingMode.HALF_UP));
	}
}

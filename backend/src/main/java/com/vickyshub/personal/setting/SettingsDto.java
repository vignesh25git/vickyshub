package com.vickyshub.personal.setting;

import java.util.List;
import java.util.Map;

public record SettingsDto(
		Boolean darkMode,
		Boolean autoExport,
		String lastAutoExport,
		String currency,
		List<String> categories,
		Map<String, List<String>> subcategories,
		List<String> paymentModes,
		Boolean taxFamiliesFixedV2) {
}

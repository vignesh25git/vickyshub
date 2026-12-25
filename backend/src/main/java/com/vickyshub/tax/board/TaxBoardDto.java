package com.vickyshub.tax.board;

import java.util.List;
import java.util.Map;

import com.vickyshub.tax.common.TaxComputeDto;
import com.vickyshub.tax.common.TaxStockDto;
import com.vickyshub.tax.dashboard.TaxTdsDto;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.year.TaxYearDto;

public record TaxBoardDto(
		String fy,
		TaxDocumentDto document,
		TaxYearDto year,
		TaxComputeDto compute,
		TaxCfgViewDto cfg,
		String cheaper,
		TaxTdsDto officeTds,
		TaxTdsDto itrTds,
		TaxStockDto stock,
		Double saleGain,
		Double advanceTotal,
		Double otherTotal,
		Double dividendTotal,
		Double propsPrincipal,
		Double hpOld,
		Double hpNew,
		Integer propsInCalc,
		List<TaxPropertyBoardRow> properties,
		List<TaxHoldingBoardRow> holdings,
		List<TaxHoldingGroupDto> holdingGroups,
		List<TaxSaleBoardRow> sales,
		TaxTakeHomeDto takeHome,
		TaxDefPackageDto definition,
		TaxFilingDto filing,
		Map<String, String> yearLabels,
		String prevFy,
		String copyPropsFrom,
		Boolean extraYear,
		Boolean empty) {
}

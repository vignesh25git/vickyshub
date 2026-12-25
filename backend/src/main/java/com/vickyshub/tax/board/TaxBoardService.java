package com.vickyshub.tax.board;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.vickyshub.tax.calc.TaxCalc;
import com.vickyshub.tax.calc.TaxCalcView;
import com.vickyshub.tax.common.TaxComputeDto;
import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.dashboard.TaxTdsDto;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.year.TaxYearDto;

@Service
public class TaxBoardService {

	private final TaxStore store;

	public TaxBoardService(TaxStore store) {
		this.store = store;
	}

	public TaxBoardDto board(String username, String fy, Integer takeHomeMonth) {
		TaxDocumentDto doc = store.document(username);
		String key = fy == null || fy.isBlank() ? (doc.fy() == null || doc.fy().isBlank() ? "2026-27" : doc.fy()) : fy;
		TaxYearDto year = doc.years() == null || doc.years().get(key) == null ? emptyYear() : doc.years().get(key);
		TaxComputeDto compute = TaxCalc.compute(doc, key);
		TaxCfgViewDto cfg = TaxCalcView.cfg(doc, key);
		TaxTdsDto officeTds = compute.tds();
		TaxTdsDto itrTds = TaxCalc.compute(doc, key).tds();
		itrTds = tdsWithAdvance(year, compute.used().total());
		String cheaper = compute.officeNew().total() <= compute.officeOld().total() ? "new" : "old";
		double remainOffice = compute.office().total() - officeTds.recoveredTds();
		double remainItr = compute.used().total() - officeTds.recoveredTds() - TaxBoardLists.advanceTotal(year);
		Map<String, String> labels = yearLabels(doc);
		String prev = prevFy(cfg.start(), labels);
		String copyFrom = copyPropsFrom(doc, key, prev);
		boolean extra = doc.extraYears() != null && doc.extraYears().containsKey(key);
		boolean empty = (doc.holdings() == null || doc.holdings().isEmpty()) && (doc.years() == null || doc.years().isEmpty());
		int inCalc = 0;
		for (var prop : year.props() == null ? List.<com.vickyshub.tax.property.TaxPropertyDto>of() : year.props()) {
			if (TaxCalcView.inCalc(prop)) {
				inCalc++;
			}
		}
		return new TaxBoardDto(
				key, doc, year, compute, cfg, cheaper, officeTds, itrTds, compute.used().st(),
				TaxBoardLists.saleGain(year), TaxBoardLists.advanceTotal(year), TaxBoardLists.otherTotal(year),
				TaxBoardLists.dividendTotal(year), TaxCalcView.propsPrincipal(year),
				TaxCalcView.houseProperty(year, "old"), TaxCalcView.houseProperty(year, "new"), inCalc,
				TaxBoardLists.properties(year), TaxBoardLists.holdings(doc), TaxBoardLists.groups(doc),
				TaxBoardLists.sales(year), TaxTakeHomeCalc.slip(year, cfg, officeTds, takeHomeMonth),
				TaxDefCalc.pack(year), new TaxFilingDto(remainOffice, remainItr, remainItr - remainOffice, officeTds.recoveredTds(), TaxBoardLists.advanceTotal(year)),
				labels, prev, copyFrom, extra, empty);
	}

	private TaxTdsDto tdsWithAdvance(TaxYearDto year, double tax) {
		return com.vickyshub.tax.calc.TaxPackCalcAccess.tds(year, tax, true);
	}

	private Map<String, String> yearLabels(TaxDocumentDto doc) {
		Map<String, String> labels = new LinkedHashMap<>();
		for (String fy : List.of("2024-25", "2025-26", "2026-27", "2027-28")) {
			labels.put(fy, "FY " + fy.replace("-", "–") + (fy.equals("2026-27") ? " (current)" : fy.equals("2027-28") ? " (next)" : " (previous)"));
		}
		if (doc.extraYears() != null) {
			doc.extraYears().forEach((fy, rule) -> labels.put(fy, rule.label() == null || rule.label().isBlank() ? "FY " + fy : rule.label()));
		}
		if (doc.years() != null) {
			doc.years().keySet().forEach(fy -> labels.putIfAbsent(fy, "FY " + fy));
		}
		return labels;
	}

	private String prevFy(Integer start, Map<String, String> labels) {
		if (start == null) {
			return null;
		}
		String key = (start - 1) + "-" + String.valueOf(start).substring(2);
		return labels.containsKey(key) ? key : null;
	}

	private String copyPropsFrom(TaxDocumentDto doc, String fy, String prev) {
		if (prev != null && doc.years() != null && doc.years().get(prev) != null && doc.years().get(prev).props() != null && !doc.years().get(prev).props().isEmpty()) {
			return prev;
		}
		if (doc.years() == null) {
			return null;
		}
		for (var entry : doc.years().entrySet()) {
			if (!entry.getKey().equals(fy) && entry.getValue().props() != null && !entry.getValue().props().isEmpty()) {
				return entry.getKey();
			}
		}
		return null;
	}

	private TaxYearDto emptyYear() {
		return new TaxYearDto("new", "", false, false, true, null, 0, false,
				new com.vickyshub.tax.year.TaxExtraDto(java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO),
				Map.of(), List.of(), Map.of(), Map.of(), Map.of(), Map.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
				null, null, null, null, null, null);
	}
}

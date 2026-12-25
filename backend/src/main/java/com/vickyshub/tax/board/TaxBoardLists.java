package com.vickyshub.tax.board;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.vickyshub.tax.calc.TaxCalc;
import com.vickyshub.tax.calc.TaxCalcView;
import com.vickyshub.tax.calc.TaxHouseCalc;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.holding.TaxHoldingDto;
import com.vickyshub.tax.property.TaxPropertyDto;
import com.vickyshub.tax.sale.TaxSaleDto;
import com.vickyshub.tax.year.TaxYearDto;

public final class TaxBoardLists {

	private TaxBoardLists() {
	}

	public static List<TaxPropertyBoardRow> properties(TaxYearDto year) {
		List<TaxPropertyBoardRow> rows = new ArrayList<>();
		for (TaxPropertyDto prop : list(year.props())) {
			boolean loan = TaxCalc.loanOn(prop);
			boolean on = TaxCalcView.inCalc(prop);
			String kind = "self".equals(prop.type()) ? "Self-occupied" : "Let-out";
			String loanText = loan
					? "Loan ₹" + Math.round(TaxCalcView.num(prop.interest())) + " int · ₹" + Math.round(TaxCalcView.num(prop.principal())) + " prin"
					: "No loan";
			String detail = "self".equals(prop.type()) ? loanText : "Rent ₹" + Math.round(TaxCalcView.num(prop.rent())) + " · " + loanText;
			rows.add(new TaxPropertyBoardRow(prop, loan, on, TaxHouseCalc.propNet(prop, "old"), TaxHouseCalc.propNet(prop, "new"), kind, detail));
		}
		return rows;
	}

	static List<TaxSaleBoardRow> sales(TaxYearDto year) {
		List<TaxSaleBoardRow> rows = new ArrayList<>();
		for (TaxSaleDto sale : list(year.sales())) {
			rows.add(new TaxSaleBoardRow(sale, TaxCalcView.num(sale.sale()) - TaxCalcView.num(sale.cost())));
		}
		return rows;
	}

	static double saleGain(TaxYearDto year) {
		double total = 0;
		for (TaxSaleDto sale : list(year.sales())) {
			total += TaxCalcView.num(sale.sale()) - TaxCalcView.num(sale.cost());
		}
		return total;
	}

	static double advanceTotal(TaxYearDto year) {
		double total = 0;
		for (var row : list(year.advance())) {
			total += TaxCalcView.num(row.amount());
		}
		return total;
	}

	static double otherTotal(TaxYearDto year) {
		double total = 0;
		for (var row : list(year.otherIncome())) {
			total += TaxCalcView.num(row.amount());
		}
		return total;
	}

	static double dividendTotal(TaxYearDto year) {
		double total = 0;
		for (var row : list(year.dividends())) {
			total += TaxCalcView.num(row.amount());
		}
		return total;
	}

	static List<TaxHoldingBoardRow> holdings(TaxDocumentDto doc) {
		List<TaxHoldingBoardRow> rows = new ArrayList<>();
		for (TaxHoldingDto lot : list(doc.holdings())) {
			double left = leftQty(doc, lot);
			rows.add(new TaxHoldingBoardRow(lot, left, left >= TaxCalcView.num(lot.qty()) - 1e-6, typeLabel(lot.type())));
		}
		return rows;
	}

	static List<TaxHoldingGroupDto> groups(TaxDocumentDto doc) {
		Map<String, TaxHoldingGroupDto> groups = new LinkedHashMap<>();
		for (TaxHoldingDto lot : list(doc.holdings())) {
			double left = leftQty(doc, lot);
			if (left <= 1e-6) {
				continue;
			}
			String key = lotKey(lot);
			TaxHoldingGroupDto prev = groups.get(key);
			double qty = (prev == null ? 0 : prev.qty()) + left;
			double cost = (prev == null ? 0 : prev.cost()) + left * (TaxCalcView.num(lot.price()) + TaxCalcView.num(lot.charges()) / Math.max(TaxCalcView.num(lot.qty()), 1e-9));
			groups.put(key, new TaxHoldingGroupDto(key, lot.name(), lot.type(), typeLabel(lot.type()), qty, cost));
		}
		return new ArrayList<>(groups.values());
	}

	public static double leftQty(TaxDocumentDto doc, TaxHoldingDto lot) {
		double sold = 0;
		if (doc.years() != null) {
			for (TaxYearDto year : doc.years().values()) {
				for (TaxSaleDto sale : list(year.sales())) {
					if (lot.id() != null && lot.id().equals(sale.lotId())) {
						sold += TaxCalcView.num(sale.qty());
					}
				}
			}
		}
		return Math.max(0, TaxCalcView.num(lot.qty()) - sold);
	}

	public static String lotKey(TaxHoldingDto lot) {
		return (lot.type() == null ? "" : lot.type()) + "|" + (lot.name() == null ? "" : lot.name().trim().toLowerCase());
	}

	static String typeLabel(String type) {
		return switch (type == null ? "" : type) {
			case "share" -> "Listed share";
			case "eqmf" -> "Equity mutual fund / ETF";
			case "goldetf" -> "Gold / silver ETF (listed)";
			case "debt" -> "Debt mutual fund";
			case "gold" -> "Physical gold";
			case "unlisted" -> "Unlisted share";
			default -> type == null ? "" : type;
		};
	}

	private static <T> List<T> list(List<T> value) {
		return value == null ? List.of() : value;
	}
}

package com.vickyshub.tax.holding;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.exception.ApiException;
import com.vickyshub.tax.board.TaxBoardLists;
import com.vickyshub.tax.calc.TaxCalcView;
import com.vickyshub.tax.common.TaxStore;
import com.vickyshub.tax.document.TaxDocumentDto;
import com.vickyshub.tax.sale.TaxSaleDto;
import com.vickyshub.tax.sale.TaxSaleService;
import com.vickyshub.tax.year.TaxYearService;

@Service
public class TaxSellService {

	private final TaxStore store;
	private final TaxSaleService sales;
	private final TaxYearService years;

	public TaxSellService(TaxStore store, TaxSaleService sales, TaxYearService years) {
		this.store = store;
		this.sales = sales;
		this.years = years;
	}

	@Transactional
	public List<TaxSaleDto> sell(String username, TaxSellRequest request) {
		if (request == null || request.date() == null || request.date().isBlank()
				|| TaxCalcView.num(request.qty()) <= 0 || TaxCalcView.num(request.price()) <= 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Enter sale date, quantity and price");
		}
		TaxDocumentDto loaded = store.document(username);
		String fy = fyOf(request.date());
		if ((loaded.years() == null || !loaded.years().containsKey(fy)) && (loaded.extraYears() == null || !loaded.extraYears().containsKey(fy))
				&& !List.of("2024-25", "2025-26", "2026-27", "2027-28").contains(fy)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "FY " + fy + " is not in your year list");
		}
		if (loaded.years() == null || !loaded.years().containsKey(fy)) {
			years.saveYear(username, fy, years.year(username, fy));
			loaded = store.document(username);
		}
		final TaxDocumentDto doc = loaded;
		List<TaxHoldingDto> lots = lotsOf(doc, request.key());
		Set<String> ids = new HashSet<>();
		lots.forEach(lot -> ids.add(lot.id()));
		if (laterSale(doc, ids, request.date())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "A later sale is already recorded. Remove it, then enter sales in date order");
		}
		List<TaxHoldingDto> open = lots.stream()
				.filter(lot -> lot.date() != null && lot.date().compareTo(request.date()) <= 0)
				.filter(lot -> TaxBoardLists.leftQty(doc, lot) > 1e-6)
				.toList();
		double available = open.stream().mapToDouble(lot -> TaxBoardLists.leftQty(doc, lot)).sum();
		if (TaxCalcView.num(request.qty()) > available + 1e-6) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "You did not hold that many units on that date");
		}
		double need = TaxCalcView.num(request.qty());
		List<TaxSaleDto> created = new ArrayList<>();
		for (TaxHoldingDto lot : open) {
			if (need <= 1e-6) {
				break;
			}
			double left = TaxBoardLists.leftQty(doc, lot);
			double qty = Math.min(left, need);
			need -= qty;
			double unit = TaxCalcView.num(lot.price());
			if (equity(lot.type()) && lot.date() != null && lot.date().compareTo("2018-02-01") < 0 && TaxCalcView.num(lot.fmv()) > 0) {
				unit = Math.max(TaxCalcView.num(lot.price()), Math.min(TaxCalcView.num(lot.fmv()), TaxCalcView.num(request.price())));
			}
			double sale = round2(qty * TaxCalcView.num(request.price()));
			double cost = round2(qty * unit + TaxCalcView.num(lot.charges()) * qty / Math.max(TaxCalcView.num(lot.qty()), 1e-9)
					+ TaxCalcView.num(request.charges()) * qty / TaxCalcView.num(request.qty()));
			created.add(sales.createSale(username, fy, new TaxSaleDto(null, lot.id(), lot.date(), request.date(), lot.name(),
					BigDecimal.valueOf(qty), BigDecimal.valueOf(sale), BigDecimal.valueOf(cost), cgKind(lot, request.date()))));
		}
		return created;
	}

	private List<TaxHoldingDto> lotsOf(TaxDocumentDto doc, String key) {
		return (doc.holdings() == null ? List.<TaxHoldingDto>of() : doc.holdings()).stream()
				.filter(lot -> TaxBoardLists.lotKey(lot).equals(key))
				.sorted(Comparator.comparing(lot -> lot.date() == null ? "" : lot.date()))
				.toList();
	}

	private boolean laterSale(TaxDocumentDto doc, Set<String> ids, String date) {
		if (doc.years() == null) {
			return false;
		}
		return doc.years().values().stream()
				.flatMap(year -> (year.sales() == null ? List.<TaxSaleDto>of() : year.sales()).stream())
				.anyMatch(sale -> sale.lotId() != null && ids.contains(sale.lotId()) && sale.date() != null && sale.date().compareTo(date) > 0);
	}

	private String fyOf(String iso) {
		LocalDate date = LocalDate.parse(iso);
		int start = date.getMonthValue() >= 4 ? date.getYear() : date.getYear() - 1;
		return start + "-" + String.valueOf(start + 1).substring(2);
	}

	private String cgKind(TaxHoldingDto lot, String sellDate) {
		if ("debt".equals(lot.type()) && lot.date() != null && lot.date().compareTo("2023-04-01") >= 0) {
			return "ot-st";
		}
		LocalDate buy = LocalDate.parse(lot.date());
		int months = monthsFor(lot.type());
		String limit = buy.plusMonths(months).toString();
		return (equity(lot.type()) ? "eq-" : "ot-") + (sellDate.compareTo(limit) > 0 ? "lt" : "st");
	}

	private int monthsFor(String type) {
		return switch (type == null ? "" : type) {
			case "share", "eqmf", "goldetf" -> 12;
			default -> 24;
		};
	}

	private boolean equity(String type) {
		return "share".equals(type) || "eqmf".equals(type);
	}

	private double round2(double value) {
		return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
	}
}

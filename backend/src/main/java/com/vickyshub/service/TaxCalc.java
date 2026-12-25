package com.vickyshub.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class TaxCalc {

	private TaxCalc() {
	}

	static Map<String, Object> compute(Map<String, Object> doc, String fy) {
		String key = fy == null || fy.isBlank() ? String.valueOf(doc.getOrDefault("fy", "2026-27")) : fy;
		Map<String, Object> yearCfg = cfg(doc, key);
		Map<String, Object> d = year(doc, key);
		Map<String, Double> t = totals(d);
		Map<String, Object> c80 = map(d.get("c80"));
		setAd(c80, "pf", t.get("pf"), null);
		setAd(c80, "vpf", t.get("vpf"), null);
		double principal = propsPrincipal(d);
		setAd(c80, "hlPrincipal", principal, null);
		double prevHl = num(map(d.get("extra")).get("houseLoanPrev"));
		double rent = num(map(d.get("extra")).get("rentPaid"));
		List<Map<String, Object>> months = list(d.get("months"));
		for (Map<String, Object> month : months) {
			month.put("hraEx", hraMonth(month, rent, bool(d.get("metro"))));
			month.put("foodEx", Math.min(num(month.get("food")), num(yearCfg.get("foodCap"))));
		}
		Map<String, Double> t2 = totals(d);
		double c80Salary = sumAd(c80, List.of("pf", "vpf", "ppf", "ssa", "nsc", "nscInt", "lic", "ulip", "tuition", "elss", "pension", "fd", "hlPrincipal", "npsCcd1"));
		double c80raw = c80Salary + prevHl;
		double c80Itr = Math.min(c80raw, 150000);
		double c80Office = Math.min(Math.max(0, c80Salary - principal), 150000);
		double via = sumAd(map(d.get("via")), List.of("medPrem", "medSr", "disabled", "medTreat"))
				+ num(map(d.get("extra")).get("eduLoan"))
				+ num(map(d.get("extra")).get("donation"));
		double nps1b = Math.min(sumAd(map(d.get("ccd")), List.of("nps1b")), 50000);
		double nps2 = sumAd(map(d.get("ccd")), List.of("nps2"));
		double hpOld = houseProperty(d, "old");
		double hpNew = houseProperty(d, "new");
		double prof = ptOn(d) ? t.get("pt") : 0;
		map(d.get("extra")).put("profTax", prof);
		Map<String, Double> oth = otherTotals(d);
		Map<String, Double> stAll = stockTotals(d);

		Map<String, Object> used = pack(yearCfg, d, t2, String.valueOf(d.getOrDefault("regime", "new")), false, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		Map<String, Object> office = pack(yearCfg, d, t2, String.valueOf(d.getOrDefault("regime", "new")), true, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		Map<String, Object> neu = pack(yearCfg, d, t2, "new", false, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		Map<String, Object> old = pack(yearCfg, d, t2, "old", false, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		Map<String, Object> officeNew = pack(yearCfg, d, t2, "new", true, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);
		Map<String, Object> officeOld = pack(yearCfg, d, t2, "old", true, hpOld, hpNew, c80Itr, c80Office, nps1b, nps2, via, prof, oth, stAll);

		Map<String, Object> declared = new LinkedHashMap<>();
		declared.put("c80", c80raw);
		declared.put("c80Capped", c80Itr);
		declared.put("c80OfficeRaw", Math.max(0, c80Salary - principal));
		declared.put("nps1b", nps1b);
		declared.put("nps2", nps2);
		declared.put("via", via);
		declared.put("hra", t2.get("hraEx"));
		declared.put("food", t2.get("foodEx"));
		declared.put("pf", t.get("pf"));
		declared.put("rent", rent);
		declared.put("hpLoss", hpOld < 0 ? Math.abs(hpOld) : 0);
		declared.put("other", oth.get("total"));
		declared.put("tta", Math.min(oth.get("sb"), 10000));

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("fy", key);
		out.put("t", t2);
		out.put("used", used);
		out.put("office", office);
		out.put("neu", neu);
		out.put("old", old);
		out.put("officeNew", officeNew);
		out.put("officeOld", officeOld);
		out.put("c80raw", c80raw);
		out.put("hp", houseProperty(d, String.valueOf(d.getOrDefault("regime", "new"))));
		out.put("declared", declared);
		out.put("tds", tdsPlan(d, num(office.get("total")), false));
		out.put("months", months);
		return out;
	}

	static Map<String, Object> dashboard(Map<String, Object> doc) {
		Map<String, Object> computed = compute(doc, String.valueOf(doc.getOrDefault("fy", "2026-27")));
		Map<String, Object> officeNew = map(computed.get("officeNew"));
		Map<String, Object> officeOld = map(computed.get("officeOld"));
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("fy", computed.get("fy"));
		out.put("newTax", officeNew.get("total"));
		out.put("oldTax", officeOld.get("total"));
		out.put("cheaper", num(officeNew.get("total")) <= num(officeOld.get("total")) ? "new" : "old");
		out.put("tds", computed.get("tds"));
		out.put("empty", list(doc.get("holdings")).isEmpty() && map(doc.get("years")).isEmpty());
		return out;
	}

	private static Map<String, Object> pack(
			Map<String, Object> year,
			Map<String, Object> d,
			Map<String, Double> t2,
			String regime,
			boolean skipProp,
			double hpOld,
			double hpNew,
			double c80Itr,
			double c80Office,
			double nps1b,
			double nps2,
			double via,
			double prof,
			Map<String, Double> oth,
			Map<String, Double> stAll) {
		double std = "new".equals(regime) ? num(year.get("stdNew")) : num(year.get("stdOld"));
		double hraEx = "old".equals(regime) ? t2.get("hraEx") : 0;
		double foodEx = ("new".equals(regime) && !bool(year.get("foodNew"))) ? 0 : t2.get("foodEx");
		double hpAmt = skipProp ? 0 : ("new".equals(regime) ? hpNew : hpOld);
		double c80 = "old".equals(regime) ? (skipProp ? c80Office : c80Itr) : 0;
		double tta = ("old".equals(regime) && !skipProp) ? Math.min(oth.get("sb"), 10000) : 0;
		Map<String, Double> st = skipProp ? zeroStock() : stAll;
		Map<String, Object> cg = cgTax(year, st);
		double otherInc = skipProp ? 0 : oth.get("total") + st.get("dividends") + num(cg.get("otStNet"));
		double gti = t2.get("gross") - Math.min(std, t2.get("gross")) - hraEx - foodEx - prof + hpAmt + otherInc;
		double ti = gti;
		if ("old".equals(regime)) {
			ti = gti - c80 - nps1b - nps2 - via - tta;
		}
		else {
			ti = gti - nps2;
		}
		ti = Math.max(0, Math.round(ti));
		List<Map<String, Object>> slabs = list(year.get("new".equals(regime) ? "newSlabs" : "oldSlabs"));
		Map<String, Object> rebate = map(year.get("new".equals(regime) ? "rebateNew" : "rebateOld"));
		Map<String, Object> slab = slabTax(ti, slabs);
		double rebateAmt = ti <= num(rebate.get("limit")) ? Math.min(num(slab.get("tax")), num(rebate.get("max"))) : 0;
		double after = Math.max(0, num(slab.get("tax")) - rebateAmt);
		if ("new".equals(regime) && ti > num(rebate.get("limit")) && num(slab.get("tax")) > (ti - num(rebate.get("limit")))) {
			after = ti - num(rebate.get("limit"));
			rebateAmt = num(slab.get("tax")) - after;
		}
		double cess = (after + num(cg.get("special"))) * 0.04;
		double total = Math.round(after + num(cg.get("special")) + cess);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("std", std);
		out.put("hraEx", hraEx);
		out.put("foodEx", foodEx);
		out.put("gti", gti);
		out.put("ti", ti);
		out.put("tax", slab.get("tax"));
		out.put("rebateAmt", rebateAmt);
		out.put("cess", cess);
		out.put("total", total);
		out.put("rows", slab.get("rows"));
		out.put("hp", hpAmt);
		out.put("c80", c80);
		out.put("nps1b", "old".equals(regime) ? nps1b : 0);
		out.put("nps2", nps2);
		out.put("via", "old".equals(regime) ? via : 0);
		out.put("otherInc", otherInc);
		out.put("tta", tta);
		out.put("dividend", st.get("dividends"));
		out.put("otSt", cg.get("otStNet"));
		out.put("cg", cg);
		out.put("st", st);
		return out;
	}

	private static Map<String, Object> cfg(Map<String, Object> doc, String fy) {
		Map<String, Object> listed = defaultYear(fy);
		Map<String, Object> extra = map(map(doc.get("extraYears")).get(fy));
		if (!extra.isEmpty()) {
			listed.putAll(extra);
		}
		Map<String, Object> d = year(doc, fy);
		if (d.get("newSlabs") != null) {
			listed.put("newSlabs", d.get("newSlabs"));
		}
		if (d.get("oldSlabs") != null) {
			listed.put("oldSlabs", d.get("oldSlabs"));
		}
		if (d.get("stdNew") != null) {
			listed.put("stdNew", d.get("stdNew"));
		}
		if (d.get("stdOld") != null) {
			listed.put("stdOld", d.get("stdOld"));
		}
		if (d.get("foodCap") != null) {
			listed.put("foodCap", d.get("foodCap"));
		}
		if (d.get("foodNew") != null) {
			listed.put("foodNew", d.get("foodNew"));
		}
		return listed;
	}

	private static Map<String, Object> defaultYear(String fy) {
		int start = 2026;
		try {
			start = Integer.parseInt(fy.substring(0, 4));
		}
		catch (Exception ignored) {
		}
		Map<String, Object> year = new LinkedHashMap<>();
		year.put("label", "FY " + fy);
		year.put("start", start);
		year.put("newSlabs", start <= 2024 ? newSlabsA() : newSlabsB());
		year.put("oldSlabs", oldSlabs());
		year.put("stdNew", 75000);
		year.put("stdOld", 50000);
		year.put("rebateNew", start <= 2024 ? rebate(700000, 25000) : rebate(1200000, 60000));
		year.put("rebateOld", rebate(500000, 12500));
		year.put("foodCap", start >= 2026 ? 8800 : 2200);
		year.put("foodNew", start >= 2026);
		year.put("stcgEq", start >= 2025 ? 0.20 : 0.15);
		year.put("ltcgEq", start >= 2025 ? 0.125 : 0.10);
		year.put("ltcgEx", start >= 2025 ? 125000 : 100000);
		year.put("ltcgOt", 0.125);
		return year;
	}

	private static List<Map<String, Object>> newSlabsA() {
		return slabs(new double[][] { { 300000, 0 }, { 700000, 0.05 }, { 1000000, 0.10 }, { 1200000, 0.15 }, { 1500000, 0.20 }, { Double.POSITIVE_INFINITY, 0.30 } });
	}

	private static List<Map<String, Object>> newSlabsB() {
		return slabs(new double[][] { { 400000, 0 }, { 800000, 0.05 }, { 1200000, 0.10 }, { 1600000, 0.15 }, { 2000000, 0.20 }, { 2400000, 0.25 }, { Double.POSITIVE_INFINITY, 0.30 } });
	}

	private static List<Map<String, Object>> oldSlabs() {
		return slabs(new double[][] { { 250000, 0 }, { 500000, 0.05 }, { 1000000, 0.20 }, { Double.POSITIVE_INFINITY, 0.30 } });
	}

	private static List<Map<String, Object>> slabs(double[][] rows) {
		List<Map<String, Object>> out = new ArrayList<>();
		for (double[] row : rows) {
			Map<String, Object> slab = new LinkedHashMap<>();
			slab.put("upto", Double.isInfinite(row[0]) ? null : row[0]);
			slab.put("rate", row[1]);
			out.add(slab);
		}
		return out;
	}

	private static Map<String, Object> rebate(double limit, double max) {
		return Map.of("limit", limit, "max", max);
	}

	private static Map<String, Double> totals(Map<String, Object> d) {
		Map<String, Double> t = emptyMonth();
		for (Map<String, Object> month : list(d.get("months"))) {
			for (String key : t.keySet()) {
				t.put(key, t.get(key) + num(month.get(key)));
			}
		}
		t.put("grossCore", t.get("basic") + t.get("hra") + t.get("special") + t.get("conveyance") + t.get("medical") + t.get("payout") + t.get("arrears"));
		t.put("gross", t.get("grossCore") + (bool(d.get("foodAddToGross")) ? t.get("food") : 0));
		return t;
	}

	private static Map<String, Double> emptyMonth() {
		Map<String, Double> month = new LinkedHashMap<>();
		for (String key : List.of("basic", "hra", "special", "conveyance", "medical", "payout", "arrears", "food", "pf", "vpf", "pt", "it", "hraEx", "foodEx")) {
			month.put(key, 0d);
		}
		return month;
	}

	private static double hraMonth(Map<String, Object> month, double rentAnnual, boolean metro) {
		double rent = rentAnnual / 12d;
		double hra = num(month.get("hra"));
		double basic = num(month.get("basic"));
		if (hra == 0 || rent == 0 || basic == 0) {
			return 0;
		}
		return Math.max(0, Math.min(hra, Math.min(Math.max(0, rent - 0.1 * basic), (metro ? 0.5 : 0.4) * basic)));
	}

	private static double houseProperty(Map<String, Object> d, String regime) {
		double letNet = 0;
		double selfInterest = 0;
		for (Map<String, Object> prop : list(d.get("props"))) {
			if (prop.get("inCalc") != null && !bool(prop.get("inCalc"))) {
				continue;
			}
			double interest = loanOn(prop) ? num(prop.get("interest")) : 0;
			if ("self".equals(prop.get("type"))) {
				selfInterest += interest;
				continue;
			}
			double nav = Math.max(0, num(prop.get("rent")) - num(prop.get("muni")));
			letNet += nav - nav * 0.3 - interest;
		}
		if ("new".equals(regime)) {
			return letNet > 0 ? letNet : 0;
		}
		double net = letNet - Math.min(selfInterest, 200000);
		if (net >= 0) {
			return net;
		}
		return Math.max(net, -200000);
	}

	private static boolean loanOn(Map<String, Object> prop) {
		if (prop.get("hasLoan") != null && !bool(prop.get("hasLoan"))) {
			return false;
		}
		return bool(prop.get("hasLoan")) || num(prop.get("interest")) > 0 || num(prop.get("principal")) > 0;
	}

	private static double propsPrincipal(Map<String, Object> d) {
		double total = 0;
		for (Map<String, Object> prop : list(d.get("props"))) {
			if ((prop.get("inCalc") == null || bool(prop.get("inCalc"))) && loanOn(prop)) {
				total += num(prop.get("principal"));
			}
		}
		return total;
	}

	private static Map<String, Double> otherTotals(Map<String, Object> d) {
		double total = 0;
		double sb = 0;
		for (Map<String, Object> row : list(d.get("otherIncome"))) {
			total += num(row.get("amount"));
			if (bool(row.get("tta"))) {
				sb += num(row.get("amount"));
			}
		}
		return Map.of("total", total, "sb", sb);
	}

	private static Map<String, Double> stockTotals(Map<String, Object> d) {
		Map<String, Double> out = zeroStock();
		for (Map<String, Object> row : list(d.get("dividends"))) {
			out.put("dividends", out.get("dividends") + num(row.get("amount")));
		}
		for (Map<String, Object> row : list(d.get("sales"))) {
			double gain = num(row.get("sale")) - num(row.get("cost"));
			String kind = String.valueOf(row.getOrDefault("kind", "eq-st"));
			if ("eq-lt".equals(kind)) {
				out.put("eqLt", out.get("eqLt") + gain);
			}
			else if ("ot-st".equals(kind)) {
				out.put("otSt", out.get("otSt") + gain);
			}
			else if ("ot-lt".equals(kind)) {
				out.put("otLt", out.get("otLt") + gain);
			}
			else {
				out.put("eqSt", out.get("eqSt") + gain);
			}
		}
		return out;
	}

	private static Map<String, Double> zeroStock() {
		Map<String, Double> out = new LinkedHashMap<>();
		out.put("dividends", 0d);
		out.put("eqSt", 0d);
		out.put("eqLt", 0d);
		out.put("otSt", 0d);
		out.put("otLt", 0d);
		return out;
	}

	private static Map<String, Object> cgTax(Map<String, Object> year, Map<String, Double> st) {
		Map<String, Double> g = new LinkedHashMap<>();
		g.put("eqSt", Math.max(0, st.get("eqSt")));
		g.put("otSt", Math.max(0, st.get("otSt")));
		g.put("eqLt", Math.max(0, st.get("eqLt")));
		g.put("otLt", Math.max(0, st.get("otLt")));
		setOff(Math.max(0, -st.get("eqSt")) + Math.max(0, -st.get("otSt")), g, List.of("otSt", "eqSt", "otLt", "eqLt"));
		setOff(Math.max(0, -st.get("eqLt")) + Math.max(0, -st.get("otLt")), g, List.of("otLt", "eqLt"));
		double eqLtTaxable = Math.max(0, g.get("eqLt") - num(year.get("ltcgEx")));
		double eqSt = g.get("eqSt") * num(year.get("stcgEq"));
		double eqLt = eqLtTaxable * num(year.get("ltcgEq"));
		double otLt = g.get("otLt") * num(year.get("ltcgOt"));
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("eqSt", eqSt);
		out.put("eqLt", eqLt);
		out.put("otLt", otLt);
		out.put("special", eqSt + eqLt + otLt);
		out.put("otStNet", g.get("otSt"));
		out.put("eqLtTaxable", eqLtTaxable);
		return out;
	}

	private static void setOff(double loss, Map<String, Double> gains, List<String> keys) {
		for (String key : keys) {
			double used = Math.min(loss, gains.get(key));
			gains.put(key, gains.get(key) - used);
			loss -= used;
		}
	}

	private static Map<String, Object> slabTax(double income, List<Map<String, Object>> slabs) {
		double tax = 0;
		double prev = 0;
		List<Map<String, Object>> rows = new ArrayList<>();
		double ti = Math.max(0, income);
		for (Map<String, Object> slab : slabs) {
			double upto = slab.get("upto") == null ? Double.POSITIVE_INFINITY : num(slab.get("upto"));
			double amt = Math.max(0, Math.min(ti, upto) - prev);
			double piece = amt * num(slab.get("rate"));
			if (amt > 0) {
				rows.add(Map.of("amt", amt, "rate", num(slab.get("rate")), "tax", piece));
			}
			tax += piece;
			prev = upto;
			if (ti <= upto) {
				break;
			}
		}
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("tax", tax);
		out.put("rows", rows);
		return out;
	}

	private static Map<String, Object> tdsPlan(Map<String, Object> d, double tax, boolean includeAdvance) {
		List<String> months = List.of("April", "May", "June", "July", "August", "September", "October", "November", "December", "January", "February", "March");
		List<Map<String, Object>> rows = list(d.get("months"));
		int last = -1;
		double recoveredTds = 0;
		for (int i = 0; i < rows.size(); i++) {
			double it = num(rows.get(i).get("it"));
			recoveredTds += it;
			if (it > 0) {
				last = i;
			}
		}
		double adv = 0;
		if (includeAdvance) {
			for (Map<String, Object> row : list(d.get("advance"))) {
				adv += num(row.get("amount"));
			}
		}
		double recovered = recoveredTds + adv;
		int leftMonths = 11 - last;
		String next = last < 11 ? months.get(last + 1) : null;
		double remain = Math.round(tax - recovered);
		double planned = leftMonths > 0 ? Math.round(remain / leftMonths) : 0;
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("last", last);
		out.put("lastName", last >= 0 ? months.get(last) : null);
		out.put("next", next);
		out.put("leftMonths", leftMonths);
		out.put("recoveredTds", recoveredTds);
		out.put("adv", adv);
		out.put("recovered", recovered);
		out.put("remain", remain);
		out.put("planned", planned);
		return out;
	}

	private static boolean ptOn(Map<String, Object> d) {
		return d.get("ptDeduct") == null || bool(d.get("ptDeduct"));
	}

	private static void setAd(Map<String, Object> section, String key, Double a, Double d) {
		Map<String, Object> row = map(section.get(key));
		if (a != null) {
			row.put("a", a);
		}
		if (d != null) {
			row.put("d", d);
		}
		section.put(key, row);
	}

	private static double sumAd(Map<String, Object> section, List<String> keys) {
		double total = 0;
		for (String key : keys) {
			Map<String, Object> row = map(section.get(key));
			total += num(row.get("a")) + num(row.get("d")) + num(row.get("pe"));
		}
		return total;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> year(Map<String, Object> doc, String fy) {
		Object years = doc.get("years");
		if (years instanceof Map<?, ?> map && map.get(fy) instanceof Map<?, ?> year) {
			return (Map<String, Object>) year;
		}
		return new LinkedHashMap<>();
	}

	@SuppressWarnings("unchecked")
	static Map<String, Object> map(Object value) {
		return value instanceof Map<?, ?> map ? (Map<String, Object>) map : new LinkedHashMap<>();
	}

	@SuppressWarnings("unchecked")
	static List<Map<String, Object>> list(Object value) {
		return value instanceof List<?> list ? (List<Map<String, Object>>) list : List.of();
	}

	static double num(Object value) {
		if (value == null || String.valueOf(value).isBlank()) {
			return 0;
		}
		try {
			return Math.max(0, Double.parseDouble(String.valueOf(value).replace(",", "")));
		}
		catch (Exception ex) {
			return 0;
		}
	}

	static boolean bool(Object value) {
		if (value instanceof Boolean flag) {
			return flag;
		}
		return "true".equalsIgnoreCase(String.valueOf(value));
	}
}

package com.vickyshub.grocery.correction;

import java.util.Locale;

import org.springframework.stereotype.Component;

@Component
public class ItemNameMatcher {

	public boolean similarNames(String a, String b) {
		String x = squash(a);
		String y = squash(b);
		if (x.isEmpty() || y.isEmpty()) {
			return false;
		}
		if (x.equals(y)) {
			return true;
		}
		if (Math.min(x.length(), y.length()) >= 5 && (x.contains(y) || y.contains(x))) {
			return true;
		}
		return 1 - (double) levenshtein(x, y) / Math.max(x.length(), y.length()) >= 0.8;
	}

	public String normalizeName(String value) {
		return value == null ? "" : value.trim().replaceAll("\\s+", " ");
	}

	public String caseSpaceKey(String value) {
		return normalizeName(value).toLowerCase(Locale.ROOT);
	}

	private String squash(String value) {
		return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
	}

	private int levenshtein(String a, String b) {
		int[] prev = new int[b.length() + 1];
		for (int j = 0; j <= b.length(); j++) {
			prev[j] = j;
		}
		for (int i = 1; i <= a.length(); i++) {
			int[] cur = new int[b.length() + 1];
			cur[0] = i;
			for (int j = 1; j <= b.length(); j++) {
				cur[j] = Math.min(Math.min(prev[j] + 1, cur[j - 1] + 1), prev[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
			}
			prev = cur;
		}
		return prev[b.length()];
	}
}

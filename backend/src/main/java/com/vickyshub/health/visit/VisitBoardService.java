package com.vickyshub.health.visit;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.vickyshub.health.common.HealthStore;

@Service
public class VisitBoardService {

	private final HealthStore store;
	private final VisitService visits;

	public VisitBoardService(HealthStore store, VisitService visits) {
		this.store = store;
		this.visits = visits;
	}

	public List<VisitCardDto> board(String username) {
		return visits.list(username).stream().map(this::card).toList();
	}

	private VisitCardDto card(VisitDto visit) {
		String day = "—";
		String month = "—";
		if (visit.date() != null && visit.date().length() >= 10) {
			LocalDate date = LocalDate.parse(visit.date().substring(0, 10));
			day = String.format("%02d", date.getDayOfMonth());
			month = date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + String.valueOf(date.getYear()).substring(2);
		}
		Integer days = store.calc().daysUntil(visit.nextReview());
		String label = "";
		String cls = "";
		if (days != null) {
			if (days < 0) {
				label = "Overdue " + Math.abs(days) + "d";
				cls = "soon";
			}
			else if (days == 0) {
				label = "Today!";
				cls = "today";
			}
			else {
				label = "In " + days + "d";
			}
		}
		return new VisitCardDto(visit, day, month, days, label, cls);
	}
}

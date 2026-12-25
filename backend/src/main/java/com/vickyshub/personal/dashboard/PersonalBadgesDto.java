package com.vickyshub.personal.dashboard;

public record PersonalBadgesDto(
		long dues,
		boolean tax,
		long subs,
		boolean subsHot,
		long utilities,
		boolean utilitiesHot,
		boolean reminders,
		long todos,
		boolean rentals,
		long cards,
		boolean cardsHot,
		boolean budget) {
}

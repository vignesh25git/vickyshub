package com.vickyshub.personal.board;

public record RentalBoardStats(
		int rentedCount,
		int vacantCount,
		int collectedCount,
		String nextExpiry,
		String nextTitle,
		String nextStatus,
		boolean expiringSoon) {
}

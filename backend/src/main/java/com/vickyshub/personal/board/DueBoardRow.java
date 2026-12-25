package com.vickyshub.personal.board;

import com.vickyshub.personal.due.DueDto;

public record DueBoardRow(
		DueDto due,
		Integer days,
		String statusPill,
		String statusLabel) {
}

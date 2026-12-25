package com.vickyshub.personal.board;

import java.util.List;

public record PersonalTodayDto(List<PersonalEventBoard> overdue, List<PersonalEventBoard> dueToday) {
}

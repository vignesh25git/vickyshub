package com.vickyshub.personal.board;

import com.vickyshub.personal.calc.PersonalDueLabel;
import com.vickyshub.personal.reminder.ReminderDto;

public record ReminderBoardRow(ReminderDto reminder, PersonalDueLabel due, Integer days) {
}

package com.vickyshub.personal.dashboard;

import java.math.BigDecimal;

public record GraphPointDto(String month, BigDecimal value, boolean selected) {
}

package com.vickyshub.dto;

import java.util.List;

public record LeaveHolidayImportRequest(String mode, List<LeaveHolidayRequest> holidays) {
}

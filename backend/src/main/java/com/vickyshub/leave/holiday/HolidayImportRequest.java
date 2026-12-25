package com.vickyshub.leave.holiday;

import java.util.List;

public record HolidayImportRequest(String mode, List<HolidayRequest> holidays) {
}

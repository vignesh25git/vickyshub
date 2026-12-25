package com.vickyshub.health.document;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vickyshub.health.inventory.InventoryDto;
import com.vickyshub.health.medicine.MedicineDto;
import com.vickyshub.health.schedule.ScheduleDto;
import com.vickyshub.health.visit.VisitDto;
import com.vickyshub.health.vital.VitalDto;

public record HealthKeysDto(
		@JsonProperty("mht-visits") List<VisitDto> visits,
		@JsonProperty("mht-medicines") List<MedicineDto> medicines,
		@JsonProperty("mht-schedule") List<ScheduleDto> schedule,
		@JsonProperty("mht-inventory") List<InventoryDto> inventory,
		@JsonProperty("mht-vitals") List<VitalDto> vitals) {
}

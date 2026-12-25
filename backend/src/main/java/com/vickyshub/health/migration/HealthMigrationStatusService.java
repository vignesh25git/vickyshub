package com.vickyshub.health.migration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HealthMigrationStatusService {

	private static final Logger log = LoggerFactory.getLogger(HealthMigrationStatusService.class);
	static final int MESSAGE_LIMIT = 500;

	private final HealthMigrationRunRepository runs;
	private final HealthMigrationSkipRepository skips;

	public HealthMigrationStatusService(HealthMigrationRunRepository runs, HealthMigrationSkipRepository skips) {
		this.runs = runs;
		this.skips = skips;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public HealthMigrationRun start(Long userId) {
		HealthMigrationRun run = runs.findByUserId(userId).orElseGet(HealthMigrationRun::new);
		run.setUserId(userId);
		run.setStatus("RUNNING");
		run.setStartedAt(Instant.now());
		run.setFinishedAt(null);
		run.setMessage(null);
		if (run.getId() == null) {
			run.setJsonImportDone(false);
			run.setInventoryQtyBefore(BigDecimal.ZERO);
			run.setInventoryQtyAfter(BigDecimal.ZERO);
		}
		HealthMigrationRun saved = runs.save(run);
		skips.deleteByRunId(saved.getId());
		return saved;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void finish(Long runId, String status, String message, Counts counts, boolean jsonImportDone) {
		HealthMigrationRun run = runs.findById(runId).orElseThrow();
		run.setStatus(status);
		run.setFinishedAt(Instant.now());
		run.setMessage(clip(runId, message));
		run.setJsonImportDone(jsonImportDone || run.isJsonImportDone());
		if (counts != null) {
			run.setVisitCountBefore(counts.visitBefore());
			run.setVisitCountAfter(counts.visitAfter());
			run.setMedicineCountBefore(counts.medicineBefore());
			run.setMedicineCountAfter(counts.medicineAfter());
			run.setScheduleCountBefore(counts.scheduleBefore());
			run.setScheduleCountAfter(counts.scheduleAfter());
			run.setInventoryCountBefore(counts.inventoryBefore());
			run.setInventoryCountAfter(counts.inventoryAfter());
			run.setVitalCountBefore(counts.vitalBefore());
			run.setVitalCountAfter(counts.vitalAfter());
			run.setInventoryQtyBefore(counts.qtyBefore());
			run.setInventoryQtyAfter(counts.qtyAfter());
		}
		runs.save(run);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void saveSkips(Long runId, List<HealthMigrationSkip> rows) {
		for (HealthMigrationSkip row : rows) {
			row.setRunId(runId);
			skips.save(row);
		}
	}

	static String clip(Long runId, String message) {
		if (message == null || message.length() <= MESSAGE_LIMIT) {
			return message;
		}
		log.warn("Health migration run {} full message: {}", runId, message);
		return message.substring(0, MESSAGE_LIMIT);
	}

	public record Counts(
			int visitBefore, int visitAfter,
			int medicineBefore, int medicineAfter,
			int scheduleBefore, int scheduleAfter,
			int inventoryBefore, int inventoryAfter,
			int vitalBefore, int vitalAfter,
			BigDecimal qtyBefore, BigDecimal qtyAfter) {
	}
}

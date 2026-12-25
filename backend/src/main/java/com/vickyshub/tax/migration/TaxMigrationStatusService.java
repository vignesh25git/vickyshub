package com.vickyshub.tax.migration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaxMigrationStatusService {

	private static final Logger log = LoggerFactory.getLogger(TaxMigrationStatusService.class);
	static final int MESSAGE_LIMIT = 500;

	private final TaxMigrationRunRepository runs;
	private final TaxMigrationSkipRepository skips;

	public TaxMigrationStatusService(TaxMigrationRunRepository runs, TaxMigrationSkipRepository skips) {
		this.runs = runs;
		this.skips = skips;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public TaxMigrationRun start(Long userId) {
		TaxMigrationRun run = runs.findByUserId(userId).orElseGet(TaxMigrationRun::new);
		run.setUserId(userId);
		run.setStatus("RUNNING");
		run.setStartedAt(Instant.now());
		run.setFinishedAt(null);
		run.setMessage(null);
		if (run.getId() == null) {
			run.setJsonImportDone(false);
			zeroTotals(run);
		}
		TaxMigrationRun saved = runs.save(run);
		skips.deleteByRunId(saved.getId());
		return saved;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void finish(Long runId, String status, String message, Counts counts, boolean jsonImportDone) {
		TaxMigrationRun run = runs.findById(runId).orElseThrow();
		run.setStatus(status);
		run.setFinishedAt(Instant.now());
		run.setMessage(clip(runId, message));
		run.setJsonImportDone(jsonImportDone || run.isJsonImportDone());
		if (counts != null) {
			run.setYearCountBefore(counts.yearBefore());
			run.setYearCountAfter(counts.yearAfter());
			run.setMonthCountBefore(counts.monthBefore());
			run.setMonthCountAfter(counts.monthAfter());
			run.setHoldingCountBefore(counts.holdingBefore());
			run.setHoldingCountAfter(counts.holdingAfter());
			run.setSaleCountBefore(counts.saleBefore());
			run.setSaleCountAfter(counts.saleAfter());
			run.setPropertyCountBefore(counts.propertyBefore());
			run.setPropertyCountAfter(counts.propertyAfter());
			run.setEarnTotalBefore(counts.earnTotalBefore());
			run.setEarnTotalAfter(counts.earnTotalAfter());
			run.setRentTotalBefore(counts.rentTotalBefore());
			run.setRentTotalAfter(counts.rentTotalAfter());
			run.setSaleTotalBefore(counts.saleTotalBefore());
			run.setSaleTotalAfter(counts.saleTotalAfter());
			run.setOtherTotalBefore(counts.otherTotalBefore());
			run.setOtherTotalAfter(counts.otherTotalAfter());
		}
		runs.save(run);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void saveSkips(Long runId, List<TaxMigrationSkip> rows) {
		for (TaxMigrationSkip row : rows) {
			row.setRunId(runId);
			skips.save(row);
		}
	}

	static String clip(Long runId, String message) {
		if (message == null || message.length() <= MESSAGE_LIMIT) {
			return message;
		}
		log.warn("Tax migration run {} full message: {}", runId, message);
		return message.substring(0, MESSAGE_LIMIT);
	}

	private void zeroTotals(TaxMigrationRun run) {
		run.setEarnTotalBefore(BigDecimal.ZERO);
		run.setEarnTotalAfter(BigDecimal.ZERO);
		run.setRentTotalBefore(BigDecimal.ZERO);
		run.setRentTotalAfter(BigDecimal.ZERO);
		run.setSaleTotalBefore(BigDecimal.ZERO);
		run.setSaleTotalAfter(BigDecimal.ZERO);
		run.setOtherTotalBefore(BigDecimal.ZERO);
		run.setOtherTotalAfter(BigDecimal.ZERO);
	}

	public record Counts(
			int yearBefore, int yearAfter,
			int monthBefore, int monthAfter,
			int holdingBefore, int holdingAfter,
			int saleBefore, int saleAfter,
			int propertyBefore, int propertyAfter,
			BigDecimal earnTotalBefore, BigDecimal earnTotalAfter,
			BigDecimal rentTotalBefore, BigDecimal rentTotalAfter,
			BigDecimal saleTotalBefore, BigDecimal saleTotalAfter,
			BigDecimal otherTotalBefore, BigDecimal otherTotalAfter) {
	}
}

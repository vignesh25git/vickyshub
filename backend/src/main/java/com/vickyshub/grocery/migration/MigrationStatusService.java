package com.vickyshub.grocery.migration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MigrationStatusService {

	private final MigrationRunRepository runs;
	private final MigrationSkipRepository skips;

	public MigrationStatusService(MigrationRunRepository runs, MigrationSkipRepository skips) {
		this.runs = runs;
		this.skips = skips;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public MigrationRun start(Long userId) {
		MigrationRun run = runs.findByUserId(userId).orElseGet(MigrationRun::new);
		run.setUserId(userId);
		run.setStatus("RUNNING");
		run.setStartedAt(Instant.now());
		run.setFinishedAt(null);
		run.setPurchaseCountBefore(0);
		run.setPurchaseCountAfter(0);
		run.setItemCountBefore(0);
		run.setItemCountAfter(0);
		run.setTotalBefore(BigDecimal.ZERO);
		run.setTotalAfter(BigDecimal.ZERO);
		run.setMessage(null);
		if (run.getId() == null) {
			run.setJsonImportDone(false);
		}
		MigrationRun saved = runs.save(run);
		skips.deleteByRunId(saved.getId());
		return saved;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void finish(Long runId, String status, String message, Counts counts, boolean jsonImportDone) {
		MigrationRun run = runs.findById(runId).orElseThrow();
		run.setStatus(status);
		run.setFinishedAt(Instant.now());
		run.setMessage(message);
		run.setJsonImportDone(jsonImportDone || run.isJsonImportDone());
		if (counts != null) {
			run.setPurchaseCountBefore(counts.purchaseBefore());
			run.setPurchaseCountAfter(counts.purchaseAfter());
			run.setItemCountBefore(counts.itemBefore());
			run.setItemCountAfter(counts.itemAfter());
			run.setTotalBefore(counts.totalBefore());
			run.setTotalAfter(counts.totalAfter());
		}
		runs.save(run);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void saveSkips(Long runId, List<MigrationSkip> rows) {
		for (MigrationSkip row : rows) {
			row.setRunId(runId);
			skips.save(row);
		}
	}

	public record Counts(
			int purchaseBefore,
			int purchaseAfter,
			int itemBefore,
			int itemAfter,
			BigDecimal totalBefore,
			BigDecimal totalAfter) {
	}
}

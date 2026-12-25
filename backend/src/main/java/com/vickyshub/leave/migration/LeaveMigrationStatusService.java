package com.vickyshub.leave.migration;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service("leaveMigrationStatusService")
public class LeaveMigrationStatusService {

	private static final Logger log = LoggerFactory.getLogger(LeaveMigrationStatusService.class);
	static final int MESSAGE_LIMIT = 500;

	private final LeaveMigrationRunRepository runs;
	private final LeaveMigrationSkipRepository skips;

	public LeaveMigrationStatusService(LeaveMigrationRunRepository runs, LeaveMigrationSkipRepository skips) {
		this.runs = runs;
		this.skips = skips;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public LeaveMigrationRun start(Long userId) {
		LeaveMigrationRun run = runs.findByUserId(userId).orElseGet(LeaveMigrationRun::new);
		run.setUserId(userId);
		run.setStatus("RUNNING");
		run.setStartedAt(Instant.now());
		run.setFinishedAt(null);
		run.setMessage(null);
		if (run.getId() == null) {
			run.setJsonImportDone(false);
		}
		LeaveMigrationRun saved = runs.save(run);
		skips.deleteByRunId(saved.getId());
		return saved;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void finish(Long runId, String status, String message, Counts counts, boolean jsonImportDone) {
		LeaveMigrationRun run = runs.findById(runId).orElseThrow();
		run.setStatus(status);
		run.setFinishedAt(Instant.now());
		run.setMessage(clip(runId, message));
		run.setJsonImportDone(jsonImportDone || run.isJsonImportDone());
		if (counts != null) {
			run.setHolidayCountBefore(counts.holidayBefore());
			run.setHolidayCountAfter(counts.holidayAfter());
			run.setPlannedCountBefore(counts.plannedBefore());
			run.setPlannedCountAfter(counts.plannedAfter());
			run.setActualCountBefore(counts.actualBefore());
			run.setActualCountAfter(counts.actualAfter());
			run.setNoteCountBefore(counts.noteBefore());
			run.setNoteCountAfter(counts.noteAfter());
		}
		runs.save(run);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void saveSkip(LeaveMigrationSkip skip) {
		skips.save(skip);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void saveSkips(Long runId, java.util.List<LeaveMigrationSkip> rows) {
		for (LeaveMigrationSkip row : rows) {
			row.setRunId(runId);
			skips.save(row);
		}
	}

	static String clip(Long runId, String message) {
		if (message == null || message.length() <= MESSAGE_LIMIT) {
			return message;
		}
		log.warn("Leave migration run {} full message: {}", runId, message);
		return message.substring(0, MESSAGE_LIMIT);
	}

	public record Counts(
			int holidayBefore, int holidayAfter,
			int plannedBefore, int plannedAfter,
			int actualBefore, int actualAfter,
			int noteBefore, int noteAfter) {
	}
}

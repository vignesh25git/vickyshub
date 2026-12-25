package com.vickyshub.personal.migration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersonalMigrationStatusService {

	private static final Logger log = LoggerFactory.getLogger(PersonalMigrationStatusService.class);
	static final int MESSAGE_LIMIT = 500;

	private final PersonalMigrationRunRepository runs;
	private final PersonalMigrationSkipRepository skips;

	public PersonalMigrationStatusService(PersonalMigrationRunRepository runs, PersonalMigrationSkipRepository skips) {
		this.runs = runs;
		this.skips = skips;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public PersonalMigrationRun start(Long userId) {
		PersonalMigrationRun run = runs.findByUserId(userId).orElseGet(PersonalMigrationRun::new);
		run.setUserId(userId);
		run.setStatus("RUNNING");
		run.setStartedAt(Instant.now());
		run.setFinishedAt(null);
		run.setMessage(null);
		if (run.getId() == null) {
			run.setJsonImportDone(false);
			zeroTotals(run);
		}
		PersonalMigrationRun saved = runs.save(run);
		skips.deleteByRunId(saved.getId());
		return saved;
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void finish(Long runId, String status, String message, Counts counts, boolean jsonImportDone) {
		PersonalMigrationRun run = runs.findById(runId).orElseThrow();
		run.setStatus(status);
		run.setFinishedAt(Instant.now());
		run.setMessage(clip(runId, message));
		run.setJsonImportDone(jsonImportDone || run.isJsonImportDone());
		if (counts != null) {
			run.setDueCountBefore(counts.dueBefore());
			run.setDueCountAfter(counts.dueAfter());
			run.setTaxCountBefore(counts.taxBefore());
			run.setTaxCountAfter(counts.taxAfter());
			run.setUtilityCountBefore(counts.utilityBefore());
			run.setUtilityCountAfter(counts.utilityAfter());
			run.setSubscriptionCountBefore(counts.subscriptionBefore());
			run.setSubscriptionCountAfter(counts.subscriptionAfter());
			run.setExpenseCountBefore(counts.expenseBefore());
			run.setExpenseCountAfter(counts.expenseAfter());
			run.setPurchaseCountBefore(counts.purchaseBefore());
			run.setPurchaseCountAfter(counts.purchaseAfter());
			run.setDocumentCountBefore(counts.documentBefore());
			run.setDocumentCountAfter(counts.documentAfter());
			run.setRentalCountBefore(counts.rentalBefore());
			run.setRentalCountAfter(counts.rentalAfter());
			run.setCardCountBefore(counts.cardBefore());
			run.setCardCountAfter(counts.cardAfter());
			run.setBudgetCountBefore(counts.budgetBefore());
			run.setBudgetCountAfter(counts.budgetAfter());
			run.setReminderCountBefore(counts.reminderBefore());
			run.setReminderCountAfter(counts.reminderAfter());
			run.setTodoCountBefore(counts.todoBefore());
			run.setTodoCountAfter(counts.todoAfter());
			run.setExpenseTotalBefore(counts.expenseTotalBefore());
			run.setExpenseTotalAfter(counts.expenseTotalAfter());
			run.setPurchaseTotalBefore(counts.purchaseTotalBefore());
			run.setPurchaseTotalAfter(counts.purchaseTotalAfter());
			run.setDueTotalBefore(counts.dueTotalBefore());
			run.setDueTotalAfter(counts.dueTotalAfter());
			run.setTaxTotalBefore(counts.taxTotalBefore());
			run.setTaxTotalAfter(counts.taxTotalAfter());
			run.setUtilityTotalBefore(counts.utilityTotalBefore());
			run.setUtilityTotalAfter(counts.utilityTotalAfter());
			run.setSubscriptionTotalBefore(counts.subscriptionTotalBefore());
			run.setSubscriptionTotalAfter(counts.subscriptionTotalAfter());
			run.setRentTotalBefore(counts.rentTotalBefore());
			run.setRentTotalAfter(counts.rentTotalAfter());
			run.setBudgetTotalBefore(counts.budgetTotalBefore());
			run.setBudgetTotalAfter(counts.budgetTotalAfter());
		}
		runs.save(run);
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void saveSkips(Long runId, List<PersonalMigrationSkip> rows) {
		for (PersonalMigrationSkip row : rows) {
			row.setRunId(runId);
			skips.save(row);
		}
	}

	static String clip(Long runId, String message) {
		if (message == null || message.length() <= MESSAGE_LIMIT) {
			return message;
		}
		log.warn("Personal migration run {} full message: {}", runId, message);
		return message.substring(0, MESSAGE_LIMIT);
	}

	private void zeroTotals(PersonalMigrationRun run) {
		run.setExpenseTotalBefore(BigDecimal.ZERO);
		run.setExpenseTotalAfter(BigDecimal.ZERO);
		run.setPurchaseTotalBefore(BigDecimal.ZERO);
		run.setPurchaseTotalAfter(BigDecimal.ZERO);
		run.setDueTotalBefore(BigDecimal.ZERO);
		run.setDueTotalAfter(BigDecimal.ZERO);
		run.setTaxTotalBefore(BigDecimal.ZERO);
		run.setTaxTotalAfter(BigDecimal.ZERO);
		run.setUtilityTotalBefore(BigDecimal.ZERO);
		run.setUtilityTotalAfter(BigDecimal.ZERO);
		run.setSubscriptionTotalBefore(BigDecimal.ZERO);
		run.setSubscriptionTotalAfter(BigDecimal.ZERO);
		run.setRentTotalBefore(BigDecimal.ZERO);
		run.setRentTotalAfter(BigDecimal.ZERO);
		run.setBudgetTotalBefore(BigDecimal.ZERO);
		run.setBudgetTotalAfter(BigDecimal.ZERO);
	}

	public record Counts(
			int dueBefore, int dueAfter,
			int taxBefore, int taxAfter,
			int utilityBefore, int utilityAfter,
			int subscriptionBefore, int subscriptionAfter,
			int expenseBefore, int expenseAfter,
			int purchaseBefore, int purchaseAfter,
			int documentBefore, int documentAfter,
			int rentalBefore, int rentalAfter,
			int cardBefore, int cardAfter,
			int budgetBefore, int budgetAfter,
			int reminderBefore, int reminderAfter,
			int todoBefore, int todoAfter,
			BigDecimal expenseTotalBefore, BigDecimal expenseTotalAfter,
			BigDecimal purchaseTotalBefore, BigDecimal purchaseTotalAfter,
			BigDecimal dueTotalBefore, BigDecimal dueTotalAfter,
			BigDecimal taxTotalBefore, BigDecimal taxTotalAfter,
			BigDecimal utilityTotalBefore, BigDecimal utilityTotalAfter,
			BigDecimal subscriptionTotalBefore, BigDecimal subscriptionTotalAfter,
			BigDecimal rentTotalBefore, BigDecimal rentTotalAfter,
			BigDecimal budgetTotalBefore, BigDecimal budgetTotalAfter) {
	}
}

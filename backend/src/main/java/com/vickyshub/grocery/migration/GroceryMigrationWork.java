package com.vickyshub.grocery.migration;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class GroceryMigrationWork {

	private final GroceryMigrationService migration;
	private final TransactionTemplate transaction;

	public GroceryMigrationWork(@Lazy GroceryMigrationService migration, PlatformTransactionManager transactionManager) {
		this.migration = migration;
		this.transaction = new TransactionTemplate(transactionManager);
	}

	public MigrationStatusService.Counts run(Long userId, java.util.List<MigrationSkip> skipRows) {
		return transaction.execute(status -> migration.migrateUserInTransaction(userId, skipRows));
	}
}

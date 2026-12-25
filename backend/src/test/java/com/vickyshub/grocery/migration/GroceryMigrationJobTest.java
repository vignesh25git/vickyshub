package com.vickyshub.grocery.migration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;

class GroceryMigrationJobTest {

	@Test
	void migrationProblemDoesNotStopTheAppFromStarting() {
		GroceryMigrationService migration = mock(GroceryMigrationService.class);
		doThrow(new IllegalStateException("migration exploded")).when(migration).migrateAll();
		GroceryMigrationJob job = new GroceryMigrationJob(migration);
		assertDoesNotThrow(() -> job.run(null));
	}
}

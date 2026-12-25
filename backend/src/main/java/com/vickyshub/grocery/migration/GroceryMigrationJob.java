package com.vickyshub.grocery.migration;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(30)
public class GroceryMigrationJob implements ApplicationRunner {

	private final GroceryMigrationService migration;

	public GroceryMigrationJob(GroceryMigrationService migration) {
		this.migration = migration;
	}

	@Override
	public void run(ApplicationArguments args) {
		migration.migrateAll();
	}
}

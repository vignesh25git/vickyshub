package com.vickyshub.grocery.migration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(30)
public class GroceryMigrationJob implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(GroceryMigrationJob.class);

	private final GroceryMigrationService migration;

	public GroceryMigrationJob(GroceryMigrationService migration) {
		this.migration = migration;
	}

	@Override
	public void run(ApplicationArguments args) {
		try {
			migration.migrateAll();
		}
		catch (RuntimeException ex) {
			log.error("Grocery migration did not finish. The app will still start.", ex);
		}
	}
}

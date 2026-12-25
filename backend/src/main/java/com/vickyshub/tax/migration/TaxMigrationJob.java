package com.vickyshub.tax.migration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(34)
public class TaxMigrationJob implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(TaxMigrationJob.class);

	private final TaxMigrationService migration;

	public TaxMigrationJob(TaxMigrationService migration) {
		this.migration = migration;
	}

	@Override
	public void run(ApplicationArguments args) {
		try {
			migration.migrateAll();
		}
		catch (RuntimeException ex) {
			log.error("Tax migration did not finish. The app will still start.", ex);
		}
	}
}

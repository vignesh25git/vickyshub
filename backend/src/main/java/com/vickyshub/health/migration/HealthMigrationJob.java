package com.vickyshub.health.migration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(32)
public class HealthMigrationJob implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(HealthMigrationJob.class);

	private final HealthMigrationService migration;

	public HealthMigrationJob(HealthMigrationService migration) {
		this.migration = migration;
	}

	@Override
	public void run(ApplicationArguments args) {
		try {
			migration.migrateAll();
		}
		catch (RuntimeException ex) {
			log.error("Health migration did not finish. The app will still start.", ex);
		}
	}
}

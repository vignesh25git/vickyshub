package com.vickyshub.personal.migration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(33)
public class PersonalMigrationJob implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(PersonalMigrationJob.class);

	private final PersonalMigrationService migration;

	public PersonalMigrationJob(PersonalMigrationService migration) {
		this.migration = migration;
	}

	@Override
	public void run(ApplicationArguments args) {
		try {
			migration.migrateAll();
		}
		catch (RuntimeException ex) {
			log.error("Personal migration did not finish. The app will still start.", ex);
		}
	}
}

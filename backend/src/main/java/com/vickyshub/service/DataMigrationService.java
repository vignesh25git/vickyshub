package com.vickyshub.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.vickyshub.dto.GroceryPurchaseRequest;
import com.vickyshub.dto.LeaveBackupRequest;
import com.vickyshub.entity.GroceryState;
import com.vickyshub.entity.HealthState;
import com.vickyshub.entity.LeaveState;
import com.vickyshub.entity.PersonalState;
import com.vickyshub.entity.TaxState;
import com.vickyshub.entity.UserAccount;
import com.vickyshub.repository.GroceryPurchaseRepository;
import com.vickyshub.repository.GroceryStateRepository;
import com.vickyshub.repository.HealthStateRepository;
import com.vickyshub.repository.LeaveStateRepository;
import com.vickyshub.repository.PersonalStateRepository;
import com.vickyshub.repository.TaxStateRepository;
import com.vickyshub.repository.UserAccountRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
@Order(10)
public class DataMigrationService implements ApplicationRunner {

	private final JdbcTemplate jdbc;
	private final UserAccountRepository users;
	private final GroceryStateRepository groceryStates;
	private final GroceryPurchaseRepository groceryPurchases;
	private final GroceryService grocery;
	private final LeaveStateRepository leaveStates;
	private final LeaveService leave;
	private final HealthStateRepository healthStates;
	private final HealthService health;
	private final PersonalStateRepository personalStates;
	private final PersonaService persona;
	private final TaxStateRepository taxStates;
	private final TaxService tax;
	private final ObjectMapper mapper;

	public DataMigrationService(
			JdbcTemplate jdbc,
			UserAccountRepository users,
			GroceryStateRepository groceryStates,
			GroceryPurchaseRepository groceryPurchases,
			GroceryService grocery,
			LeaveStateRepository leaveStates,
			LeaveService leave,
			HealthStateRepository healthStates,
			HealthService health,
			PersonalStateRepository personalStates,
			PersonaService persona,
			TaxStateRepository taxStates,
			TaxService tax,
			ObjectMapper mapper) {
		this.jdbc = jdbc;
		this.users = users;
		this.groceryStates = groceryStates;
		this.groceryPurchases = groceryPurchases;
		this.grocery = grocery;
		this.leaveStates = leaveStates;
		this.leave = leave;
		this.healthStates = healthStates;
		this.health = health;
		this.personalStates = personalStates;
		this.persona = persona;
		this.taxStates = taxStates;
		this.tax = tax;
		this.mapper = mapper;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		copyUsers();
		copyGrocery();
		copyLeave();
		copyHealth();
		copyPersonal();
		copyTax();
	}

	private void copyUsers() {
		if (users.count() > 0) {
			return;
		}
		Integer oldCount = jdbc.queryForObject(
				"select count(*) from information_schema.tables where table_schema = 'vickyshub' and table_name = 'users'",
				Integer.class);
		if (oldCount == null || oldCount == 0) {
			return;
		}
		jdbc.update("""
				insert into hub.users (id, username, full_name, email, password_hash, role, status, created_at)
				select id, username, full_name, email, password_hash, role, status, created_at
				from vickyshub.users
				""");
	}

	private void copyGrocery() {
		for (GroceryState state : groceryStates.findAll()) {
			if (groceryPurchases.countByUserId(state.getUserId()) > 0) {
				continue;
			}
			UserAccount user = users.findById(state.getUserId()).orElse(null);
			if (user == null) {
				continue;
			}
			try {
				JsonNode root = mapper.readTree(state.getPayload());
				List<GroceryPurchaseRequest> purchases = new ArrayList<>();
				JsonNode list = root.isArray() ? root : root.path("purchases");
				if (list.isArray()) {
					for (JsonNode node : list) {
						if (!node.hasNonNull("item") || !node.hasNonNull("date") || !node.hasNonNull("price")) {
							continue;
						}
						purchases.add(new GroceryPurchaseRequest(
								node.path("item").asText(),
								node.path("price").decimalValue(),
								node.path("qty").isMissingNode() ? BigDecimal.ONE : node.path("qty").decimalValue(),
								node.path("unit").asText("kg"),
								LocalDate.parse(node.path("date").asText().substring(0, 10)),
								node.path("store").asText("")));
					}
				}
				List<String> okPairs = new ArrayList<>();
				JsonNode pairs = root.path("okPairs");
				if (pairs.isArray()) {
					pairs.forEach(pair -> okPairs.add(pair.asText()));
				}
				grocery.replaceFromBackup(user.getUsername(), purchases, okPairs);
			}
			catch (Exception ignored) {
				// Keep the old JSON if one user's payload cannot be read.
			}
		}
	}

	private void copyLeave() {
		for (LeaveState state : leaveStates.findAll()) {
			if (leave.hasRows(state.getUserId())) {
				continue;
			}
			UserAccount user = users.findById(state.getUserId()).orElse(null);
			if (user == null) {
				continue;
			}
			try {
				JsonNode root = mapper.readTree(state.getPayload());
				if (root == null || root.isEmpty()) {
					continue;
				}
				LeaveBackupRequest request = mapper.treeToValue(root, LeaveBackupRequest.class);
				leave.replaceFromBackup(user.getUsername(), request);
			}
			catch (Exception ignored) {
				// Keep the old JSON if one user's payload cannot be read.
			}
		}
	}

	private void copyHealth() {
		for (HealthState state : healthStates.findAll()) {
			if (health.hasRows(state.getUserId())) {
				continue;
			}
			UserAccount user = users.findById(state.getUserId()).orElse(null);
			if (user == null) {
				continue;
			}
			try {
				JsonNode root = mapper.readTree(state.getPayload());
				if (root == null || root.isEmpty()) {
					continue;
				}
				health.migrate(user.getUsername(), root);
			}
			catch (Exception ignored) {
				// Keep the old JSON if one user's payload cannot be read.
			}
		}
	}

	private void copyPersonal() {
		for (PersonalState state : personalStates.findAll()) {
			if (persona.hasRows(state.getUserId())) {
				continue;
			}
			UserAccount user = users.findById(state.getUserId()).orElse(null);
			if (user == null) {
				continue;
			}
			try {
				JsonNode root = mapper.readTree(state.getPayload());
				if (root == null || root.isEmpty()) {
					continue;
				}
				persona.migrate(user.getUsername(), root);
			}
			catch (Exception ignored) {
				// Keep the old JSON if one user's payload cannot be read.
			}
		}
	}

	private void copyTax() {
		for (TaxState state : taxStates.findAll()) {
			if (tax.hasRows(state.getUserId())) {
				continue;
			}
			UserAccount user = users.findById(state.getUserId()).orElse(null);
			if (user == null) {
				continue;
			}
			try {
				JsonNode root = mapper.readTree(state.getPayload());
				if (root == null || root.isEmpty()) {
					continue;
				}
				tax.migrate(user.getUsername(), root);
			}
			catch (Exception ignored) {
				// Keep the old JSON if one user's payload cannot be read.
			}
		}
	}
}

package com.vickyshub.personal.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.vickyshub.personal.expense.ExpenseCategory;
import com.vickyshub.personal.expense.ExpenseSubcategory;
import com.vickyshub.personal.expense.PaymentMode;
import com.vickyshub.personal.setting.Setting;
import com.vickyshub.personal.setting.SettingsDto;

@Component
public class PersonalSeed {

	private static final List<String> DEFAULT_CATEGORIES = List.of(
			"Food", "Travel", "Groceries", "Bills", "Tax", "Health", "Education", "Shopping", "Fuel", "Entertainment", "Other");
	private static final List<String> DEFAULT_MODES = List.of("Cash", "Card 1", "Card 2", "Amazon Pay");

	private final PersonalStore store;
	private final PersonalMapper mapper;

	public PersonalSeed(PersonalStore store, PersonalMapper mapper) {
		this.store = store;
		this.mapper = mapper;
	}

	public void clear(Long userId) {
		store.ccReviews.deleteByUserId(userId);
		store.ccPayments.deleteByUserId(userId);
		store.rentPayments.deleteByUserId(userId);
		store.subscriptionRenewals.deleteByUserId(userId);
		store.taxes.deleteByUserId(userId);
		store.utilities.deleteByUserId(userId);
		store.subscriptions.deleteByUserId(userId);
		store.cards.deleteByUserId(userId);
		store.rentals.deleteByUserId(userId);
		store.taxFamilies.deleteByUserId(userId);
		store.utilityFamilies.deleteByUserId(userId);
		store.subscriptionFamilies.deleteByUserId(userId);
		store.subcategories.deleteByUserId(userId);
		store.categories.deleteByUserId(userId);
		store.paymentModes.deleteByUserId(userId);
		store.dues.deleteByUserId(userId);
		store.expenses.deleteByUserId(userId);
		store.purchases.deleteByUserId(userId);
		store.documents.deleteByUserId(userId);
		store.budgets.deleteByUserId(userId);
		store.reminders.deleteByUserId(userId);
		store.todos.deleteByUserId(userId);
		store.settings.deleteByUserId(userId);
		store.entityManager().flush();
	}

	public void seedDefaults(Long userId, SettingsDto settingsDto) {
		Setting setting = new Setting();
		setting.setUserId(userId);
		setting.setDarkMode(settingsDto != null && Boolean.TRUE.equals(settingsDto.darkMode()));
		setting.setAutoExport(settingsDto == null || settingsDto.autoExport() == null || Boolean.TRUE.equals(settingsDto.autoExport()));
		setting.setLastAutoExport(settingsDto == null ? null : mapper.instant(settingsDto.lastAutoExport()));
		setting.setCurrency(settingsDto == null || settingsDto.currency() == null || settingsDto.currency().isBlank() ? "INR" : settingsDto.currency());
		store.settings.save(setting);

		List<String> cats = settingsDto == null || settingsDto.categories() == null || settingsDto.categories().isEmpty()
				? new ArrayList<>(DEFAULT_CATEGORIES)
				: settingsDto.categories();
		Map<String, Long> catIds = new LinkedHashMap<>();
		int order = 0;
		for (String name : cats) {
			if (name == null || name.isBlank()) {
				continue;
			}
			ExpenseCategory row = new ExpenseCategory();
			row.setUserId(userId);
			row.setName(name);
			row.setSortOrder(order++);
			store.categories.save(row);
			catIds.put(name, row.getId());
		}
		if (settingsDto != null && settingsDto.subcategories() != null) {
			settingsDto.subcategories().forEach((category, names) -> {
				Long categoryId = catIds.get(category);
				if (categoryId == null || names == null) {
					return;
				}
				int subOrder = 0;
				for (String name : names) {
					if (name == null || name.isBlank()) {
						continue;
					}
					ExpenseSubcategory row = new ExpenseSubcategory();
					row.setUserId(userId);
					row.setCategoryId(categoryId);
					row.setName(name);
					row.setSortOrder(subOrder++);
					store.subcategories.save(row);
				}
			});
		}
		List<String> modes = settingsDto == null || settingsDto.paymentModes() == null || settingsDto.paymentModes().isEmpty()
				? new ArrayList<>(DEFAULT_MODES)
				: settingsDto.paymentModes();
		int modeOrder = 0;
		for (String name : modes) {
			if (name == null || name.isBlank()) {
				continue;
			}
			PaymentMode row = new PaymentMode();
			row.setUserId(userId);
			row.setName(name);
			row.setSortOrder(modeOrder++);
			store.paymentModes.save(row);
		}
	}
}

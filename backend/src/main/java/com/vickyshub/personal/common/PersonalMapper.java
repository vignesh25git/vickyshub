package com.vickyshub.personal.common;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.vickyshub.personal.budget.Budget;
import com.vickyshub.personal.budget.BudgetDto;
import com.vickyshub.personal.card.CardCycleDto;
import com.vickyshub.personal.card.CcPayment;
import com.vickyshub.personal.card.CcPaymentDto;
import com.vickyshub.personal.card.CcStatementReview;
import com.vickyshub.personal.card.CcStatementReviewDto;
import com.vickyshub.personal.card.CreditCard;
import com.vickyshub.personal.card.CreditCardDto;
import com.vickyshub.personal.document.PersonalDocument;
import com.vickyshub.personal.document.PersonalFileDto;
import com.vickyshub.personal.due.Due;
import com.vickyshub.personal.due.DueDto;
import com.vickyshub.personal.expense.Expense;
import com.vickyshub.personal.expense.ExpenseCategory;
import com.vickyshub.personal.expense.ExpenseDto;
import com.vickyshub.personal.expense.ExpenseSubcategory;
import com.vickyshub.personal.expense.PaymentMode;
import com.vickyshub.personal.purchase.Purchase;
import com.vickyshub.personal.purchase.PurchaseDto;
import com.vickyshub.personal.reminder.Reminder;
import com.vickyshub.personal.reminder.ReminderDto;
import com.vickyshub.personal.rental.RentPayment;
import com.vickyshub.personal.rental.RentPaymentDto;
import com.vickyshub.personal.rental.Rental;
import com.vickyshub.personal.rental.RentalDto;
import com.vickyshub.personal.setting.Setting;
import com.vickyshub.personal.setting.SettingsDto;
import com.vickyshub.personal.subscription.Subscription;
import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.subscription.SubscriptionRenewal;
import com.vickyshub.personal.subscription.SubscriptionRenewalDto;
import com.vickyshub.personal.tax.TaxDto;
import com.vickyshub.personal.tax.TaxPayment;
import com.vickyshub.personal.todo.Todo;
import com.vickyshub.personal.todo.TodoDto;
import com.vickyshub.personal.calc.PersonalCalc;
import com.vickyshub.personal.utility.UtilityBill;
import com.vickyshub.personal.utility.UtilityDto;

@Component
public class PersonalMapper {

	private final PersonalCalc calc;

	public PersonalMapper(PersonalCalc calc) {
		this.calc = calc;
	}

	public DueDto toDue(Due row) {
		return new DueDto(row.getCode(), row.getTitle(), nvl(row.getPerson()), money(row.getAmount()),
				row.getDirection(), dateText(row.getDueDate()), row.getStatus(), dateText(row.getPaidOn()), nvl(row.getNotes()));
	}

	public TaxDto toTax(TaxPayment row, String familyCode, Boolean current) {
		return new TaxDto(row.getCode(), nvl(row.getTitle()), row.getTaxType(), nvl(row.getAccount()), row.getFyStart(),
				nvl(row.getHalf()), nvl(row.getPeriodLabel()), money(row.getAmount()), dateText(row.getPaidOn()),
				dateText(row.getNextDue()), nvl(row.getNotes()), familyCode, current);
	}

	public UtilityDto toUtility(UtilityBill row, String familyCode, String role) {
		return new UtilityDto(row.getCode(), row.getName(), nvl(row.getUtilityType()), nvl(row.getAccount()),
				money(row.getAmount()), nvl(row.getCycle()), row.getValidityDays(), dateText(row.getStartDate()),
				dateText(row.getLastPaid()), dateText(row.getNextDue()), row.getStatus(), nvl(row.getNotes()), familyCode, role);
	}

	public SubscriptionDto toSubscription(Subscription row, String familyCode) {
		return new SubscriptionDto(row.getCode(), row.getName(), money(row.getAmount()), nvl(row.getCycle()),
				dateText(row.getStartDate()), dateText(row.getLastPaid()), dateText(row.getNextDue()), nvl(row.getCategory()),
				row.getStatus(), nvl(row.getNotes()), familyCode);
	}

	public SubscriptionRenewalDto toRenewal(SubscriptionRenewal row, String familyCode) {
		return new SubscriptionRenewalDto(row.getCode(), familyCode, nvl(row.getSubscriptionCode()), money(row.getAmount()),
				nvl(row.getCycle()), dateText(row.getStartDate()), dateText(row.getLastPaid()), dateText(row.getNextDue()),
				dateText(row.getLoggedOn()));
	}

	public ExpenseDto toExpense(Expense row) {
		return new ExpenseDto(row.getCode(), row.getTitle(), money(row.getAmount()), dateText(row.getExpenseDate()),
				nvl(row.getCategory()), nvl(row.getSubcategory()), nvl(row.getPaymentMode()), nvl(row.getNotes()), row.getSourceId());
	}

	public PurchaseDto toPurchase(Purchase row) {
		return new PurchaseDto(row.getCode(), row.getTitle(), money(row.getAmount()), dateText(row.getPurchaseDate()),
				nvl(row.getVendor()), row.getWarrantyYears(), dateText(row.getWarrantyUntil()), row.getReturnStatus(),
				dateText(row.getReturnDate()), money(row.getRefundAmount()), dateText(row.getRefundDate()), nvl(row.getNotes()));
	}

	public PersonalFileDto toFile(PersonalDocument row) {
		return new PersonalFileDto(row.getCode(), row.getDocType(), row.getName(), nvl(row.getNumber()), nvl(row.getProvider()),
				money(row.getAmount()), dateText(row.getIssueDate()), dateText(row.getExpiryDate()), nvl(row.getNotes()));
	}

	public RentalDto toRental(Rental row) {
		return new RentalDto(row.getCode(), row.getTitle(), nvl(row.getTenant()), nvl(row.getPhone()), money(row.getRentAmount()),
				money(row.getAmount()), row.getRentTiming(), row.getDueDay(), dateText(row.getAgreementStart()),
				row.getAgreementMonths(), dateText(row.getAgreementEnd()), row.getStatus(), nvl(row.getNotes()),
				calc.rentTargetMonth(row.getRentTiming()));
	}

	public RentPaymentDto toRentPayment(RentPayment row, String rentalCode) {
		return new RentPaymentDto(row.getCode(), rentalCode, row.getMonthKey(), money(row.getAmount()), dateText(row.getPaidOn()));
	}

	public CreditCardDto toCard(CreditCard row, CardCycleDto cycle, Boolean cyclePaid) {
		return new CreditCardDto(row.getCode(), row.getName(), row.getBillingStartDay(), row.getBillingEndDay(),
				row.getStatementDay(), row.getGracePeriodDays(), nvl(row.getNotes()), cycle, cyclePaid);
	}

	public CcPaymentDto toCcPayment(CcPayment row, String cardCode) {
		return new CcPaymentDto(row.getCode(), cardCode, row.getPeriodKey(), dateText(row.getPaidOn()), row.isNoDue() ? true : null);
	}

	public CcStatementReviewDto toReview(CcStatementReview row, String cardCode) {
		return new CcStatementReviewDto(cardCode, row.getPeriodKey(), dateText(row.getReviewedOn()));
	}

	public BudgetDto toBudget(Budget row) {
		return new BudgetDto(row.getCode(), row.getMonthKey(), row.getCategory(), money(row.getPlanned()));
	}

	public ReminderDto toReminder(Reminder row) {
		return new ReminderDto(row.getCode(), row.getTitle(), dateText(row.getDueDate()), nvl(row.getNotes()), row.isDone());
	}

	public TodoDto toTodo(Todo row) {
		return new TodoDto(row.getCode(), row.getTitle(), row.getKind(), dateText(row.getDueDate()), money(row.getAmount()),
				nvl(row.getNotes()), row.isDone());
	}

	public SettingsDto toSettings(Setting setting, List<ExpenseCategory> cats, List<ExpenseSubcategory> subs, List<PaymentMode> modes) {
		List<String> categories = cats.stream().map(ExpenseCategory::getName).toList();
		Map<String, List<String>> subMap = new LinkedHashMap<>();
		Map<Long, String> catNames = new LinkedHashMap<>();
		cats.forEach(cat -> {
			catNames.put(cat.getId(), cat.getName());
			subMap.put(cat.getName(), new ArrayList<>());
		});
		subs.forEach(sub -> {
			String cat = catNames.get(sub.getCategoryId());
			if (cat != null) {
				subMap.get(cat).add(sub.getName());
			}
		});
		return new SettingsDto(
				setting != null && setting.isDarkMode(),
				setting == null || setting.isAutoExport(),
				setting == null || setting.getLastAutoExport() == null ? null : setting.getLastAutoExport().toString(),
				setting == null ? "INR" : setting.getCurrency(),
				categories,
				subMap,
				modes.stream().map(PaymentMode::getName).toList(),
				true);
	}

	public String code(String id) {
		return id == null || id.isBlank() ? Long.toString(System.nanoTime(), 36) : id;
	}

	public String or(String value, String fallback) {
		return value == null || value.isBlank() ? fallback : value;
	}

	public String blank(String value) {
		return value == null || value.isBlank() ? null : value;
	}

	public String nvl(String value) {
		return value == null ? "" : value;
	}

	public BigDecimal money(BigDecimal value) {
		return value == null ? BigDecimal.ZERO : value;
	}

	public LocalDate date(String value) {
		return calc.parseDate(value);
	}

	public String dateText(LocalDate date) {
		return calc.dateText(date);
	}

	public Instant instant(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return Instant.parse(value);
		}
		catch (Exception ex) {
			return null;
		}
	}

	public int day(Integer value, int fallback) {
		int raw = value == null ? fallback : value;
		return Math.min(31, Math.max(1, raw));
	}
}

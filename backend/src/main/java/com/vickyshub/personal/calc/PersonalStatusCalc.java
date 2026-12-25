package com.vickyshub.personal.calc;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.vickyshub.personal.document.PersonalFileDto;
import com.vickyshub.personal.purchase.PurchaseDto;
import com.vickyshub.personal.rental.RentalDto;
import com.vickyshub.personal.subscription.SubscriptionDto;
import com.vickyshub.personal.utility.UtilityDto;

@Component
public class PersonalStatusCalc {

	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

	private final PersonalCalc calc;

	public PersonalStatusCalc(PersonalCalc calc) {
		this.calc = calc;
	}

	public PersonalDueLabel dueLabel(String dateStr) {
		Integer d = calc.daysUntil(dateStr);
		if (d == null) {
			return new PersonalDueLabel("No date", "muted");
		}
		if (d < 0) {
			return new PersonalDueLabel(Math.abs(d) + "d overdue", "overdue");
		}
		if (d == 0) {
			return new PersonalDueLabel("Due today", "overdue");
		}
		if (d <= 7) {
			return new PersonalDueLabel("In " + d + "d", "soon");
		}
		return new PersonalDueLabel(formatDate(dateStr), "");
	}

	public String formatDate(String iso) {
		if (iso == null || iso.isBlank()) {
			return "—";
		}
		try {
			return calc.parseDate(iso).format(DATE);
		}
		catch (Exception ex) {
			return iso;
		}
	}

	public PersonalStatus utilPayStatus(UtilityDto u) {
		if ("paused".equals(u.status())) {
			return new PersonalStatus("paused", "Paused", "pill-muted", false, calc.daysUntil(u.nextDue()));
		}
		if ("stopped".equals(u.status())) {
			return new PersonalStatus("stopped", "Stopped", "pill-muted", false, calc.daysUntil(u.nextDue()));
		}
		if ("ended".equals(u.status())) {
			return new PersonalStatus("ended", "Past recharge", "pill-muted", false, calc.daysUntil(u.nextDue()));
		}
		String role = calc.nvl(u.role());
		if ("superseded".equals(role)) {
			return new PersonalStatus("renewed", "Renewed", "pill-muted", false, calc.daysUntil(u.nextDue()));
		}
		if ("upcoming".equals(role)) {
			return new PersonalStatus("upcoming", "Upcoming", "pill-muted", false, calc.daysUntil(u.nextDue()));
		}
		Integer left = calc.daysUntil(u.nextDue());
		if (left == null) {
			return new PersonalStatus("unpaid", "Active · unpaid", "pill-warn", true, null);
		}
		if (left < 0) {
			return new PersonalStatus("overdue", "Expired", "pill-low", true, left);
		}
		if (left == 0) {
			return new PersonalStatus("due", "Expires today", "pill-warn", true, left);
		}
		if (left == 1) {
			return new PersonalStatus("soon", "Expires tomorrow", "pill-warn", true, left);
		}
		return new PersonalStatus("paid", "Active now", "pill-ok", false, left);
	}

	public PersonalStatus subStatus(SubscriptionDto s) {
		if ("ended".equals(s.status())) {
			return new PersonalStatus("ended", "Past cycle", "pill-muted", false, calc.daysUntil(s.nextDue()));
		}
		if ("stopped".equals(s.status())) {
			return new PersonalStatus("stopped", "Stopped", "pill-muted", false, calc.daysUntil(s.nextDue()));
		}
		if ("paused".equals(s.status())) {
			return new PersonalStatus("paused", "Paused", "pill-muted", false, calc.daysUntil(s.nextDue()));
		}
		if (calc.oneTime(s.cycle())) {
			return new PersonalStatus("onetime", "One-time", "pill-info", false, null);
		}
		Integer left = calc.daysUntil(s.nextDue());
		if (left != null && left < 0) {
			return new PersonalStatus("overdue", "Overdue", "pill-low", true, left);
		}
		return new PersonalStatus("active", "Active", "pill-ok", false, left);
	}

	public PersonalStatus warrantyStatus(PurchaseDto p) {
		if (p.warrantyUntil() == null || p.warrantyUntil().isBlank()) {
			return null;
		}
		Integer d = calc.daysUntil(p.warrantyUntil());
		if (d == null) {
			return null;
		}
		if (d < 0) {
			return new PersonalStatus("expired", "Expired", "pill-low", true, d);
		}
		if (d == 0) {
			return new PersonalStatus("today", "Expires today", "pill-warn", true, d);
		}
		if (d <= 30) {
			return new PersonalStatus("soon", d + "d left", "pill-warn", true, d);
		}
		return new PersonalStatus("ok", "In warranty", "pill-ok", false, d);
	}

	public PersonalStatus purchaseReturnStatus(PurchaseDto p) {
		if (p.returnStatus() == null || p.returnStatus().isBlank() || "kept".equals(p.returnStatus())) {
			return null;
		}
		if ("refunded".equals(p.returnStatus())) {
			String extra = p.refundAmount() != null && p.refundAmount().compareTo(BigDecimal.ZERO) > 0
					? " · " + p.refundAmount().stripTrailingZeros().toPlainString()
					: "";
			return new PersonalStatus("refunded", "Refunded" + extra, "pill-ok", false, null);
		}
		return new PersonalStatus("pending", "Refund pending", "pill-warn", true, null);
	}

	public PersonalStatus docStatus(PersonalFileDto d) {
		if (d.expiryDate() == null || d.expiryDate().isBlank()) {
			return new PersonalStatus("none", "No expiry set", "pill-muted", false, null);
		}
		Integer days = calc.daysUntil(d.expiryDate());
		if (days == null) {
			return new PersonalStatus("none", "No expiry set", "pill-muted", false, null);
		}
		if (days < 0) {
			return new PersonalStatus("expired", "Expired", "pill-low", true, days);
		}
		if (days == 0) {
			return new PersonalStatus("today", "Expires today", "pill-warn", true, days);
		}
		if (days <= 30) {
			return new PersonalStatus("soon", "Expires in " + days + "d", "pill-warn", true, days);
		}
		if (days <= 60) {
			return new PersonalStatus("later", "Expires in " + days + "d", "pill-info", false, days);
		}
		return new PersonalStatus("ok", "Active", "pill-ok", false, days);
	}

	public PersonalStatus agreementStatus(RentalDto r) {
		if (r.agreementEnd() == null || r.agreementEnd().isBlank()) {
			return null;
		}
		Integer d = calc.daysUntil(r.agreementEnd());
		if (d == null) {
			return null;
		}
		if (d < 0) {
			return new PersonalStatus("expired", "Expired", "pill-low", true, d);
		}
		if (d == 0) {
			return new PersonalStatus("today", "Expires today", "pill-warn", true, d);
		}
		if (d <= 30) {
			return new PersonalStatus("soon", "Expires in " + d + "d", "pill-warn", true, d);
		}
		if (d <= 60) {
			return new PersonalStatus("later", "Expires in " + d + "d", "pill-info", false, d);
		}
		return new PersonalStatus("ok", "Active", "pill-ok", false, d);
	}

	public boolean alreadyRenewed(UtilityDto u, List<UtilityDto> all) {
		return all.stream().anyMatch(other -> calc.nvl(u.familyId()).equals(calc.nvl(other.familyId()))
				&& "upcoming".equals(other.role()));
	}
}

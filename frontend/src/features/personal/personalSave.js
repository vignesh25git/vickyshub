import { personalApi } from "./api/personalApi";
import { uid } from "./personalFormat";

const PATHS = {
  due: personalApi.dues,
  tax: personalApi.taxes,
  utility: personalApi.utilities,
  sub: personalApi.subscriptions,
  expense: personalApi.expenses,
  purchase: personalApi.purchases,
  document: personalApi.documents,
  rental: personalApi.rentals,
  card: personalApi.cards,
  reminder: personalApi.reminders,
  todo: personalApi.todos,
};

export function payloadFor(draft, today) {
  if (draft.type === "due") {
    return { id: draft.id, title: draft.title || "Due", person: draft.person || "", amount: Number(draft.amount) || 0, direction: draft.direction || "i_owe", dueDate: draft.dueDate || "", status: draft.status || "open", paidOn: draft.status === "paid" ? (draft.paidOn || today) : "", notes: draft.notes || "" };
  }
  if (draft.type === "tax") {
    return { id: draft.id, title: draft.title || "", type: draft.taxType || "Other", account: draft.account || "", fyStart: Number(draft.fyStart) || null, half: draft.half || "", period: "", amount: Number(draft.amount) || 0, paidOn: draft.paidOn || today, nextDue: draft.nextDue || "", notes: draft.notes || "", familyId: draft.familyId || draft.id };
  }
  if (draft.type === "utility") {
    const start = draft.startDate || draft.lastPaid || today;
    return { id: draft.id, name: draft.name || "Utility bill", type: draft.utilType || "Other", account: draft.account || "", amount: Number(draft.amount) || 0, cycle: draft.cycle || "prepaid", validityDays: Number(draft.validityDays) || 0, startDate: start, lastPaid: draft.lastPaid || start, nextDue: draft.nextDue || "", status: draft.status || "active", notes: draft.notes || "", familyId: draft.familyId || draft.id };
  }
  if (draft.type === "sub") {
    const start = draft.startDate || draft.lastPaid || today;
    return { id: draft.id, name: draft.name || "Subscription", amount: Number(draft.amount) || 0, cycle: draft.cycle || "monthly", startDate: start, lastPaid: draft.lastPaid || start, nextDue: draft.nextDue || "", category: draft.category || "Entertainment", status: draft.status || "active", notes: draft.notes || "", familyId: draft.familyId || draft.id };
  }
  if (draft.type === "expense") {
    return { id: draft.id, title: draft.title || "Expense", amount: Number(draft.amount) || 0, date: draft.date || today, category: draft.category || "Other", subcategory: draft.subcategory || "", paymentMode: draft.paymentMode || "Cash", notes: draft.notes || "", sourceId: draft.sourceId || "" };
  }
  if (draft.type === "purchase") {
    return { id: draft.id, title: draft.title || "Purchase", amount: Number(draft.amount) || 0, date: draft.date || today, vendor: draft.vendor || "", warrantyYears: Number(draft.warrantyYears) || 0, warrantyUntil: draft.warrantyUntil || "", returnStatus: draft.returnStatus || "kept", returnDate: draft.returnDate || "", refundAmount: Number(draft.refundAmount) || 0, refundDate: draft.refundDate || "", notes: draft.notes || "" };
  }
  if (draft.type === "document") {
    return { id: draft.id, type: draft.docType || "Other", name: draft.name || draft.docType || "Other", number: draft.number || "", provider: draft.provider || "", amount: Number(draft.amount) || 0, issueDate: draft.issueDate || "", expiryDate: draft.expiryDate || "", notes: draft.notes || "" };
  }
  if (draft.type === "rental") {
    return { id: draft.id, title: draft.title || "Rental", tenant: draft.tenant || "", phone: draft.phone || "", rentAmount: Number(draft.rentAmount) || 0, amount: Number(draft.rentAmount) || 0, rentTiming: draft.rentTiming || "upfront", dueDay: Number(draft.dueDay) || 1, agreementStart: draft.agreementStart || "", agreementMonths: Number(draft.agreementMonths) || 0, agreementEnd: draft.agreementEnd || "", status: draft.status || "active", notes: draft.notes || "" };
  }
  if (draft.type === "card") {
    return { id: draft.id, name: draft.name || "Credit card", billingStartDay: Number(draft.billingStartDay) || 1, billingEndDay: Number(draft.billingEndDay) || 1, statementDay: Number(draft.statementDay) || 18, gracePeriodDays: Number(draft.gracePeriodDays) || 18, notes: draft.notes || "" };
  }
  if (draft.type === "todo") {
    return { id: draft.id, title: draft.title || (draft.kind === "buy" ? "Buy item" : "Todo"), kind: draft.kind || "todo", dueDate: draft.dueDate || "", amount: draft.kind === "buy" ? Number(draft.amount) || 0 : 0, notes: draft.notes || "", done: !!draft.done };
  }
  return { id: draft.id, title: draft.title || "Reminder", dueDate: draft.dueDate || "", notes: draft.notes || "", done: !!draft.done };
}

export async function saveDraft(draft, today) {
  const api = PATHS[draft.type];
  const payload = payloadFor(draft, today);
  if (draft.id && draft.editing) return api.update(draft.id, payload);
  payload.id = payload.id || uid();
  return api.create(payload);
}

export function draftFrom(type, item, extras) {
  const base = { type, editing: !!item?.id, ...(item || {}), ...(extras || {}) };
  if (type === "tax") base.taxType = item?.type || extras?.taxType || "Income tax";
  if (type === "utility") base.utilType = item?.type || "Internet";
  if (type === "document") base.docType = item?.type || "Bike Insurance";
  return base;
}

export async function pushExpense({ title, amount, date, category, notes, sourceId }) {
  if (!Number(amount)) throw new Error("Add an amount first");
  return personalApi.expenses.create({ id: uid(), title, amount: Number(amount), date, category, notes: notes || "", sourceId });
}

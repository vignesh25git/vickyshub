import { useEffect, useRef, useState } from "react";
import EnvBadge from "../../../EnvBadge";
import { personalApi } from "../api/personalApi";
import PersonalBudgetView from "../components/PersonalBudgetView";
import PersonalCardsView from "../components/PersonalCardsView";
import PersonalDashboardView from "../components/PersonalDashboardView";
import PersonalDocumentsView from "../components/PersonalDocumentsView";
import PersonalDuesView from "../components/PersonalDuesView";
import PersonalExpensesView from "../components/PersonalExpensesView";
import PersonalFormModal from "../components/PersonalFormModal";
import PersonalGraphsView from "../components/PersonalGraphsView";
import { PersonalBudgetModal, PersonalPayModal, PersonalRenewModal } from "../components/PersonalPayModals";
import PersonalPurchasesView from "../components/PersonalPurchasesView";
import PersonalRemindersView from "../components/PersonalRemindersView";
import PersonalRentalsView from "../components/PersonalRentalsView";
import PersonalSettingsView from "../components/PersonalSettingsView";
import PersonalSidebar from "../components/PersonalSidebar";
import PersonalSubsView from "../components/PersonalSubsView";
import PersonalTaxView from "../components/PersonalTaxView";
import PersonalTodosView from "../components/PersonalTodosView";
import PersonalUtilitiesView from "../components/PersonalUtilitiesView";
import { draftFrom, pushExpense, saveDraft } from "../personalSave";
import { uid } from "../personalFormat";
import "../personal.css";
import "../personal-views.css";
import "../personal-forms.css";

export default function PersonalPage({ env }) {
  const backupRef = useRef(null);
  const [view, setView] = useState("dashboard");
  const [menuOpen, setMenuOpen] = useState(false);
  const [theme, setTheme] = useState("light");
  const [error, setError] = useState("");
  const [loaded, setLoaded] = useState(false);
  const [toast, setToast] = useState("");
  const [clock, setClock] = useState({ date: "", time: "" });
  const [board, setBoard] = useState(null);
  const [fy, setFy] = useState("");
  const [half, setHalf] = useState("H1");
  const [upcomingDays, setUpcomingDays] = useState(7);
  const [dueFilter, setDueFilter] = useState("open");
  const [taxTab, setTaxTab] = useState("all");
  const [utilFilter, setUtilFilter] = useState("current");
  const [subFilter, setSubFilter] = useState("active");
  const [subCat, setSubCat] = useState("Entertainment");
  const [expenseMonth, setExpenseMonth] = useState("");
  const [expenseCat, setExpenseCat] = useState("");
  const [expenseSub, setExpenseSub] = useState("");
  const [expenseMode, setExpenseMode] = useState("");
  const [budgetMonth, setBudgetMonth] = useState("");
  const [graphMonth, setGraphMonth] = useState("");
  const [graphCat, setGraphCat] = useState("");
  const [docFilter, setDocFilter] = useState("all");
  const [remindFilter, setRemindFilter] = useState("open");
  const [todoKind, setTodoKind] = useState("today");
  const [todoFilter, setTodoFilter] = useState("open");
  const [draft, setDraft] = useState(null);
  const [budgetDraft, setBudgetDraft] = useState(null);
  const [payDraft, setPayDraft] = useState(null);
  const [renewDraft, setRenewDraft] = useState(null);
  const currency = board?.document?.settings?.currency || "INR";
  const today = board?.today || "";

  function showToast(message) {
    setToast(message);
    setTimeout(() => setToast(""), 2200);
  }

  async function reload(extra = {}) {
    const next = await personalApi.board({
      expenseMonth: extra.expenseMonth ?? expenseMonth,
      expenseCat: extra.expenseCat ?? expenseCat,
      expenseSub: extra.expenseSub ?? expenseSub,
      expenseMode: extra.expenseMode ?? expenseMode,
      budgetMonth: extra.budgetMonth ?? budgetMonth,
      graphMonth: extra.graphMonth ?? graphMonth,
      graphCat: extra.graphCat ?? graphCat,
      upcomingDays: extra.upcomingDays ?? upcomingDays,
    });
    setBoard(next);
    setLoaded(true);
    setError("");
    if (!expenseMonth) setExpenseMonth(next.currentMonth);
    if (!budgetMonth) setBudgetMonth(next.currentMonth);
    if (!graphMonth) setGraphMonth(next.currentMonth);
    setTheme(next.document?.settings?.darkMode ? "dark" : "light");
    return next;
  }

  useEffect(() => {
    const tick = () => {
      const now = new Date();
      setClock({
        date: now.toLocaleDateString("en-GB", { weekday: "long", day: "numeric", month: "long", year: "numeric" }),
        time: now.toLocaleTimeString("en-US", { hour: "2-digit", minute: "2-digit", second: "2-digit", hour12: true }).toLowerCase(),
      });
    };
    tick();
    const id = setInterval(tick, 1000);
    personalApi.preview("fy").then((row) => { setFy(row.value); setHalf(row.hint || "H1"); }).catch(() => {});
    reload().catch((err) => { setLoaded(false); setError((err.message || "Could not load personal data") + " Saving is turned off until a successful reload."); });
    return () => clearInterval(id);
  }, []);

  useEffect(() => {
    if (!loaded) return;
    reload().catch((err) => setError(err.message));
  }, [expenseMonth, expenseCat, expenseSub, expenseMode, budgetMonth, graphMonth, graphCat, upcomingDays]);

  async function saveIfReady(work) {
    if (!loaded) { showToast("Personal data did not load. Saving is turned off."); return; }
    try { await work(); await reload(); } catch (err) { showToast(err.message || "Could not save"); }
  }

  function askDelete(message, work) {
    if (!window.confirm(message)) return;
    saveIfReady(work);
  }

  async function onSaveDraft() {
    await saveIfReady(async () => { await saveDraft(draft, today); setDraft(null); showToast("Saved"); });
  }

  return (
    <div className="personal-app" data-theme={theme}>
      <div className="personal-env"><EnvBadge env={env} /></div>
      <PersonalSidebar view={view} badges={board?.badges} clock={clock} theme={theme} empty={board?.dashboard?.empty} menuOpen={menuOpen}
        onView={(next, toggle) => { if (toggle) { setMenuOpen((open) => !open); return; } setView(next); setMenuOpen(false); if (next === "todos") setTodoKind("today"); if (next === "dashboard") setUpcomingDays(7); if (next === "utilities") setUtilFilter("current"); if (next === "expenses" && board?.currentMonth) setExpenseMonth(board.currentMonth); }}
        onTheme={() => saveIfReady(() => personalApi.saveSettings({ ...board.document.settings, darkMode: theme !== "dark" }))}
        onBackup={() => backupRef.current?.click()} />
      {menuOpen ? <div className="overlay show" onClick={() => setMenuOpen(false)} /> : null}
      <main className="main">
        {error ? <div style={{ margin: "0 0 16px", padding: "12px 14px", borderRadius: 10, background: "#fde8e8", color: "#9b1c1c" }}>{error}</div> : null}
        {view === "dashboard" ? <PersonalDashboardView board={board} upcomingDays={upcomingDays} onUpcomingDays={setUpcomingDays} currency={currency} onToggleReminder={(row) => saveIfReady(() => personalApi.reminders.update(row.id, { ...row, done: true }))} onMarkCardPaid={(id) => setPayDraft({ kind: "card", cardId: id, title: "Mark card paid", paidOn: today })} onMarkCardNoDue={(id) => saveIfReady(() => personalApi.cardPayments.create({ id: uid(), cardId: id, periodKey: board.cards.find((row) => row.card.id === id)?.card.openCycle?.periodKey, paidOn: today, noDue: true }))} onReviewStatement={(row) => saveIfReady(() => personalApi.reviewCard({ cardId: row.cardId, periodKey: row.periodKey, reviewedOn: today }))} /> : null}
        {view === "dues" ? <PersonalDuesView rows={board?.dues} filter={dueFilter} onFilter={setDueFilter} currency={currency} onAdd={() => setDraft(draftFrom("due", { status: "open", direction: "i_owe" }))} onEdit={(item) => setDraft(draftFrom("due", item))} onDelete={(item) => askDelete("Delete this due?", () => personalApi.dues.remove(item.id))} onSettle={(item) => saveIfReady(() => personalApi.dues.update(item.id, { ...item, status: "paid", paidOn: today }))} /> : null}
        {view === "tax" ? <PersonalTaxView rows={board?.taxes} stats={board?.taxStats} tab={taxTab} onTab={setTaxTab} currency={currency} onAdd={() => setDraft(draftFrom("tax", { paidOn: today, fyStart: Number(fy), half }))} onEdit={(item) => setDraft(draftFrom("tax", item))} onDelete={(item) => askDelete("Delete this tax payment?", () => personalApi.taxes.remove(item.id))} onRenew={async (tax) => { let nextFy = tax.fyStart; let nextHalf = tax.half; let nextDue = ""; if (tax.type === "Property tax" || tax.type === "Water tax") { if (tax.half === "H1") nextHalf = "H2"; else { nextHalf = "H1"; nextFy = Number(tax.fyStart || fy) + 1; } nextDue = (await personalApi.preview("tax-half-end", { fyStart: nextFy, half: nextHalf })).value; } else if (tax.fyStart) nextFy = Number(tax.fyStart) + 1; setDraft(draftFrom("tax", { type: tax.type, account: tax.account, fyStart: nextFy, half: nextHalf, amount: tax.amount, paidOn: today, nextDue, familyId: tax.familyId })); }} onExpense={(row) => saveIfReady(() => pushExpense({ title: row.tax.title || row.tax.type, amount: row.tax.amount, date: row.tax.paidOn || today, category: "Tax", notes: [row.tax.type, row.periodLabel, row.tax.notes].filter(Boolean).join(" · "), sourceId: "tax:" + row.tax.id }))} onUndo={(row) => saveIfReady(() => personalApi.expenses.remove(row.expenseId))} /> : null}
        {view === "utilities" ? <PersonalUtilitiesView rows={board?.utilities} stats={board?.utilityStats} filter={utilFilter} onFilter={setUtilFilter} currency={currency} onAdd={() => setDraft(draftFrom("utility", { startDate: today, lastPaid: today, cycle: "prepaid", status: "active" }))} onEdit={(item) => setDraft(draftFrom("utility", item))} onDelete={(item) => askDelete("Delete this bill?", () => personalApi.utilities.remove(item.id))} onRenew={(item) => setRenewDraft({ kind: "utility", item, title: "Renew " + item.name, startDate: today, paidOn: today })} onExpense={(row) => saveIfReady(() => pushExpense({ title: row.utility.name, amount: row.utility.amount, date: row.startDate || today, category: "Bills", notes: [row.utility.type, row.utility.account].filter(Boolean).join(" · "), sourceId: "utility:" + row.utility.id + ":" + (row.startDate || today) }))} onUndo={(row) => saveIfReady(() => personalApi.expenses.remove(row.expenseId))} /> : null}
        {view === "subs" ? <PersonalSubsView rows={board?.subscriptions} filter={subFilter} cat={subCat} onFilter={setSubFilter} onCat={setSubCat} currency={currency} onAdd={() => setDraft(draftFrom("sub", { startDate: today, lastPaid: today, cycle: "monthly", category: subCat, status: "active" }))} onEdit={(item) => setDraft(draftFrom("sub", item))} onDelete={(item) => askDelete("Delete this subscription?", () => personalApi.subscriptions.remove(item.id))} onRenew={(item) => setRenewDraft({ kind: "sub", item, title: "Renew " + item.name, startDate: today, paidOn: today })} onExpense={(row) => saveIfReady(() => pushExpense({ title: row.subscription.name, amount: row.subscription.amount, date: row.subscription.lastPaid || today, category: "Bills", notes: row.subscription.category, sourceId: "subscription:" + row.subscription.id }))} onUndo={(row) => saveIfReady(() => personalApi.expenses.remove(row.expenseId))} /> : null}
        {view === "expenses" ? <PersonalExpensesView board={board} month={expenseMonth || board?.currentMonth || ""} cat={expenseCat} sub={expenseSub} mode={expenseMode} currency={currency} onMonth={setExpenseMonth} onCat={setExpenseCat} onSub={setExpenseSub} onMode={setExpenseMode} onAdd={() => setDraft(draftFrom("expense", { date: today, paymentMode: "Cash" }))} onEdit={(item) => setDraft(draftFrom("expense", item))} onDelete={(item) => askDelete("Delete this expense?", () => personalApi.expenses.remove(item.id))} /> : null}
        {view === "budget" ? <PersonalBudgetView budget={board?.budget} month={budgetMonth || board?.currentMonth || ""} currency={currency} onMonth={setBudgetMonth} onEdit={() => setBudgetDraft({ month: budgetMonth || board.currentMonth, rows: board.budget.rows, values: Object.fromEntries((board.budget.rows || []).map((row) => [row.category, Number(row.planned) || ""])) })} /> : null}
        {view === "graphs" ? <PersonalGraphsView graphs={board?.graphs} month={graphMonth || board?.currentMonth || ""} cat={graphCat} currency={currency} onMonth={setGraphMonth} onCat={setGraphCat} /> : null}
        {view === "purchases" ? <PersonalPurchasesView rows={board?.purchases} currency={currency} onAdd={() => setDraft(draftFrom("purchase", { date: today, returnStatus: "kept" }))} onEdit={(item) => setDraft(draftFrom("purchase", item))} onDelete={(item) => askDelete("Delete this purchase?", () => personalApi.purchases.remove(item.id))} onReturn={(item) => saveIfReady(() => personalApi.purchases.update(item.id, { ...item, returnStatus: "pending", returnDate: today }))} onRefund={(item) => saveIfReady(() => personalApi.purchases.update(item.id, { ...item, returnStatus: "refunded", refundDate: today, refundAmount: item.refundAmount || item.amount }))} onExpense={(row) => saveIfReady(() => pushExpense({ title: row.purchase.title, amount: row.purchase.amount, date: row.purchase.date || today, category: "Shopping", sourceId: "purchase:" + row.purchase.id }))} onUndo={(row) => saveIfReady(() => personalApi.expenses.remove(row.expenseId))} /> : null}
        {view === "documents" ? <PersonalDocumentsView rows={board?.documents} filter={docFilter} onFilter={setDocFilter} onAdd={() => setDraft(draftFrom("document", {}))} onEdit={(item) => setDraft(draftFrom("document", item))} onDelete={(item) => askDelete("Delete this document?", () => personalApi.documents.remove(item.id))} onExpense={(row) => saveIfReady(() => pushExpense({ title: `${row.document.name || row.document.type} (${row.document.type})`, amount: row.document.amount, date: row.document.issueDate || today, category: "Bills", notes: [row.document.number ? "No. " + row.document.number : "", row.document.provider, row.document.notes].filter(Boolean).join(" · "), sourceId: "document:" + row.document.id }))} onUndo={(row) => saveIfReady(() => personalApi.expenses.remove(row.expenseId))} /> : null}
        {view === "rentals" ? <PersonalRentalsView rows={board?.rentals} stats={board?.rentalStats} currency={currency} onAdd={() => setDraft(draftFrom("rental", { agreementStart: today, rentTiming: "upfront", dueDay: 1, status: "active" }))} onEdit={(item) => setDraft(draftFrom("rental", item))} onDelete={(item) => askDelete("Delete this rental?", () => personalApi.rentals.remove(item.id))} onPay={(row) => setPayDraft({ kind: "rent", rentalId: row.rental.id, month: row.rentMonth, title: "Mark rent received", paidOn: today, amount: row.rental.rentAmount })} /> : null}
        {view === "cards" ? <PersonalCardsView rows={board?.cards} stats={board?.cardStats} onAdd={() => setDraft(draftFrom("card", { billingStartDay: 1, billingEndDay: 1, statementDay: 18, gracePeriodDays: 18 }))} onEdit={(item) => setDraft(draftFrom("card", item))} onDelete={(item) => askDelete("Delete this card?", () => personalApi.cards.remove(item.id))} onPay={(id) => setPayDraft({ kind: "card", cardId: id, title: "Mark card paid", paidOn: today })} onNoDue={(id) => saveIfReady(() => personalApi.cardPayments.create({ id: uid(), cardId: id, periodKey: board.cards.find((row) => row.card.id === id)?.card.openCycle?.periodKey, paidOn: today, noDue: true }))} /> : null}
        {view === "reminders" ? <PersonalRemindersView rows={board?.reminders} filter={remindFilter} onFilter={setRemindFilter} onAdd={() => setDraft(draftFrom("reminder", {}))} onEdit={(item) => setDraft(draftFrom("reminder", item))} onDelete={(item) => askDelete("Delete this reminder?", () => personalApi.reminders.remove(item.id))} onToggle={(item) => saveIfReady(() => personalApi.reminders.update(item.id, { ...item, done: !item.done }))} /> : null}
        {view === "todos" ? <PersonalTodosView todos={board?.todos} today={board?.todayTab} kind={todoKind} filter={todoFilter} currency={currency} onKind={setTodoKind} onFilter={setTodoFilter} onAdd={() => setDraft(draftFrom("todo", { kind: todoKind === "buy" ? "buy" : "todo" }))} onEdit={(item) => setDraft(draftFrom("todo", item))} onDelete={(item) => askDelete("Delete this item?", () => personalApi.todos.remove(item.id))} onToggle={(item) => saveIfReady(() => personalApi.todos.update(item.id, { ...item, done: !item.done }))} /> : null}
        {view === "settings" ? <PersonalSettingsView settings={board?.document?.settings} onSave={(settings) => saveIfReady(() => personalApi.saveSettings(settings))} /> : null}
      </main>
      <PersonalFormModal draft={draft} settings={board?.document?.settings} today={today} fy={fy} half={half} onChange={setDraft} onClose={() => setDraft(null)} onSave={onSaveDraft} />
      <PersonalBudgetModal draft={budgetDraft} currency={currency} onChange={setBudgetDraft} onClose={() => setBudgetDraft(null)} onSave={() => saveIfReady(async () => { const month = budgetDraft.month; for (const row of budgetDraft.rows) { const planned = Number(budgetDraft.values[row.category]) || 0; const existing = (board.document.budgets || []).find((item) => item.month === month && item.category === row.category); if (existing) await personalApi.budgets.update(existing.id, { ...existing, planned }); else if (planned) await personalApi.budgets.create({ id: uid(), month, category: row.category, planned }); } setBudgetDraft(null); })} />
      <PersonalPayModal draft={payDraft} onChange={setPayDraft} onClose={() => setPayDraft(null)} onSave={() => saveIfReady(async () => { if (payDraft.kind === "card") { const card = board.cards.find((row) => row.card.id === payDraft.cardId); await personalApi.cardPayments.create({ id: uid(), cardId: payDraft.cardId, periodKey: card?.card.openCycle?.periodKey, paidOn: payDraft.paidOn, noDue: false }); } else { await personalApi.rentPayments.create({ id: uid(), rentalId: payDraft.rentalId, month: payDraft.month, amount: Number(payDraft.amount) || 0, paidOn: payDraft.paidOn }); } setPayDraft(null); })} />
      <PersonalRenewModal draft={renewDraft} onChange={setRenewDraft} onClose={() => setRenewDraft(null)} onStop={() => saveIfReady(async () => { const item = renewDraft.item; if (renewDraft.kind === "utility") await personalApi.utilities.update(item.id, { ...item, status: "stopped", nextDue: "" }); else await personalApi.subscriptions.update(item.id, { ...item, status: "stopped", nextDue: "" }); setRenewDraft(null); })} onSave={() => saveIfReady(async () => { const item = renewDraft.item; if (renewDraft.kind === "utility") { await personalApi.utilities.update(item.id, { ...item, status: "ended" }); await personalApi.utilities.create({ ...item, id: uid(), startDate: renewDraft.startDate, lastPaid: renewDraft.paidOn, nextDue: "", status: "active", familyId: item.familyId || item.id }); } else { await personalApi.subscriptions.update(item.id, { ...item, status: "ended" }); await personalApi.subscriptions.create({ ...item, id: uid(), startDate: renewDraft.startDate, lastPaid: renewDraft.paidOn, nextDue: "", status: "active", familyId: item.familyId || item.id }); } setRenewDraft(null); })} />
      <input ref={backupRef} type="file" accept=".json" hidden onChange={(e) => { const file = e.target.files[0]; if (!file) return; const reader = new FileReader(); reader.onload = async () => { try { const data = JSON.parse(reader.result); if (!window.confirm("Replace ALL current data with backup?")) return; await personalApi.backup(data); showToast("Old backup loaded."); await reload(); } catch { showToast("Could not read file."); } }; reader.readAsText(file); e.target.value = ""; }} />
      {toast ? <div className="toast show">{toast}</div> : null}
    </div>
  );
}

import { useEffect, useState } from "react";
import { personalApi } from "../api/personalApi";
import {
  DOC_TYPES, RENT_TIMINGS, SUB_CATS, SUB_CYCLES, TAX_HALVES, TAX_TYPES, TODO_KINDS,
  UTILITY_CYCLES, UTILITY_TYPES, isHalfYearTax, isOneTimeSub, isPrepaidCycle,
} from "../personalFormat";
import { AreaField, DateField, Field, SelectField, TextField } from "./PersonalFormFields";

const TITLES = {
  due: ["Add due", "Edit due"], tax: ["Add tax payment", "Edit tax payment"], utility: ["Add utility bill", "Edit utility bill"],
  sub: ["Add subscription", "Edit subscription"], expense: ["Add expense", "Edit expense"], purchase: ["Add purchase", "Edit purchase"],
  rental: ["Add rental", "Edit rental"], card: ["Add credit card", "Edit credit card"], document: ["Add insurance / document", "Edit document"],
  reminder: ["Add reminder", "Edit reminder"], todo: ["Add todo", "Edit item"],
};

export default function PersonalFormModal({ draft, settings, today, fy, half, onChange, onClose, onSave }) {
  const [hint, setHint] = useState("");
  useEffect(() => {
    if (!draft) return;
    preview(draft).then((next) => {
      if (!next) return;
      setHint(next.hint || "");
      if (next.value && draft.type === "utility" && isPrepaidCycle(draft.cycle || "prepaid") && next.value !== draft.nextDue) onChange({ ...draft, nextDue: next.value });
      if (next.value && draft.type === "sub" && !isOneTimeSub(draft.cycle) && next.value !== draft.nextDue) onChange({ ...draft, nextDue: next.value });
      if (next.value && draft.type === "purchase" && next.value !== draft.warrantyUntil) onChange({ ...draft, warrantyUntil: next.value });
      if (next.value && draft.type === "rental" && next.value !== draft.agreementEnd) onChange({ ...draft, agreementEnd: next.value });
    }).catch(() => {});
  }, [draft?.type, draft?.startDate, draft?.cycle, draft?.validityDays, draft?.date, draft?.warrantyYears, draft?.agreementStart, draft?.agreementMonths, draft?.statementDay, draft?.gracePeriodDays, draft?.billingStartDay, draft?.billingEndDay]);

  if (!draft) return null;
  const editing = !!draft.id;
  const set = (patch) => onChange({ ...draft, ...patch });
  return (
    <div className="modal-backdrop show" onClick={(e) => { if (e.target.classList.contains("modal-backdrop")) onClose(); }}>
      <div className="modal">
        <h2>{TITLES[draft.type][editing ? 1 : 0]}</h2>
        {draft.type === "due" ? <DueForm draft={draft} set={set} /> : null}
        {draft.type === "tax" ? <TaxForm draft={draft} set={set} fy={fy} half={half} /> : null}
        {draft.type === "utility" ? <UtilityForm draft={draft} set={set} hint={hint} /> : null}
        {draft.type === "sub" ? <SubForm draft={draft} set={set} hint={hint} /> : null}
        {draft.type === "expense" ? <ExpenseForm draft={draft} set={set} settings={settings} /> : null}
        {draft.type === "purchase" ? <PurchaseForm draft={draft} set={set} hint={hint} /> : null}
        {draft.type === "document" ? <DocForm draft={draft} set={set} /> : null}
        {draft.type === "rental" ? <RentalForm draft={draft} set={set} hint={hint} /> : null}
        {draft.type === "card" ? <CardForm draft={draft} set={set} hint={hint} /> : null}
        {draft.type === "todo" ? <TodoForm draft={draft} set={set} /> : null}
        {draft.type === "reminder" ? <ReminderForm draft={draft} set={set} /> : null}
        <div className="modal-actions">
          <button className="btn btn-ghost" onClick={onClose}>Cancel</button>
          <button className="btn btn-primary" onClick={onSave}>Save</button>
        </div>
      </div>
    </div>
  );
}

async function preview(draft) {
  if (draft.type === "utility") return personalApi.preview("next-due", { from: draft.startDate || draft.lastPaid, cycle: draft.cycle || "prepaid", days: draft.validityDays || 0 });
  if (draft.type === "sub" && !isOneTimeSub(draft.cycle)) return personalApi.preview("next-due", { from: draft.startDate || draft.lastPaid, cycle: draft.cycle || "monthly" });
  if (draft.type === "purchase") return personalApi.preview("warranty", { date: draft.date, years: draft.warrantyYears });
  if (draft.type === "rental") return personalApi.preview("agreement", { start: draft.agreementStart, months: draft.agreementMonths });
  if (draft.type === "card") return personalApi.preview("card", { statementDay: draft.statementDay, gracePeriodDays: draft.gracePeriodDays, billingStartDay: draft.billingStartDay, billingEndDay: draft.billingEndDay });
  return null;
}

function DueForm({ draft, set }) {
  return (
    <>
      <Field label="Title"><TextField value={draft.title} onChange={(title) => set({ title })} placeholder="Rent, friend, credit card…" /></Field>
      <div className="form-row"><Field label="Person / payee"><TextField value={draft.person} onChange={(person) => set({ person })} /></Field><Field label="Amount"><TextField type="number" value={draft.amount} onChange={(amount) => set({ amount })} /></Field></div>
      <div className="form-row"><Field label="Direction"><SelectField value={draft.direction || "i_owe"} onChange={(direction) => set({ direction })} options={[{ id: "i_owe", label: "I owe" }, { id: "owed_to_me", label: "Owed to me" }]} /></Field><Field label="Due date"><DateField value={draft.dueDate} onChange={(dueDate) => set({ dueDate })} /></Field></div>
      <Field label="Status"><SelectField value={draft.status || "open"} onChange={(status) => set({ status })} options={[{ id: "open", label: "Open" }, { id: "paid", label: "Settled" }]} /></Field>
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
    </>
  );
}

function TaxForm({ draft, set, fy, half }) {
  const fyStart = String(draft.fyStart || fy || "");
  const years = [Number(fyStart) - 1, Number(fyStart), Number(fyStart) + 1].filter((y) => y > 2000).map((y) => ({ id: String(y), label: `FY ${y}–${String(y + 1).slice(2)}` }));
  const halfTax = isHalfYearTax(draft.taxType || draft.typeName || TAX_TYPES[0]);
  return (
    <>
      <div className="form-row"><Field label="Type"><SelectField value={draft.taxType || TAX_TYPES[0]} onChange={(taxType) => set({ taxType })} options={TAX_TYPES} /></Field><Field label="Property / account ref"><TextField value={draft.account} onChange={(account) => set({ account })} placeholder="4213, Home, Flat 2B…" /></Field></div>
      <Field label="Label"><TextField value={draft.title} onChange={(title) => set({ title })} placeholder="Leave blank to auto-generate from type + property" /></Field>
      <div className="form-row"><Field label="Financial year"><SelectField value={fyStart} onChange={(value) => set({ fyStart: Number(value) })} options={years} /></Field>{halfTax ? <Field label="Half"><SelectField value={draft.half || half || "H1"} onChange={(value) => set({ half: value })} options={TAX_HALVES} /></Field> : null}</div>
      <p className="form-hint">{halfTax ? "Property and water tax: Apr–Sep is 1st half, Oct–Mar is 2nd half." : "Indian FY: April to March."}</p>
      <div className="form-row"><Field label="Amount paid"><TextField type="number" value={draft.amount} onChange={(amount) => set({ amount })} /></Field><Field label="Paid on"><DateField value={draft.paidOn} onChange={(paidOn) => set({ paidOn })} /></Field></div>
      <Field label="Next due"><DateField value={draft.nextDue} onChange={(nextDue) => set({ nextDue })} /></Field>
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
    </>
  );
}

function UtilityForm({ draft, set, hint }) {
  const prepaid = isPrepaidCycle(draft.cycle || "prepaid");
  return (
    <>
      <Field label="Name"><TextField value={draft.name} onChange={(name) => set({ name })} placeholder="Hathway, Jio, TNEB…" /></Field>
      <div className="form-row"><Field label="Type"><SelectField value={draft.utilType || "Internet"} onChange={(utilType) => set({ utilType })} options={UTILITY_TYPES} /></Field><Field label="Account / consumer no."><TextField value={draft.account} onChange={(account) => set({ account })} /></Field></div>
      <div className="form-row"><Field label="Amount"><TextField type="number" value={draft.amount} onChange={(amount) => set({ amount })} /></Field><Field label="Cycle"><SelectField value={draft.cycle || "prepaid"} onChange={(cycle) => set({ cycle })} options={UTILITY_CYCLES} /></Field></div>
      {prepaid ? (
        <>
          <div className="form-row"><Field label="Start date"><DateField value={draft.startDate} onChange={(startDate) => set({ startDate, lastPaid: startDate })} /></Field><Field label="Valid for (days)"><TextField type="number" value={draft.validityDays} onChange={(validityDays) => set({ validityDays })} placeholder="30, 72, 84…" /></Field></div>
          <Field label="Expiry date"><DateField value={draft.nextDue} readOnly onChange={() => {}} /></Field>
          <p className="form-hint">{hint || "Expiry is start date + validity days."}</p>
        </>
      ) : (
        <div className="form-row"><Field label="Last paid"><DateField value={draft.lastPaid} onChange={(lastPaid) => set({ lastPaid, startDate: lastPaid })} /></Field><Field label="Next due"><DateField value={draft.nextDue} onChange={(nextDue) => set({ nextDue })} /></Field></div>
      )}
      <Field label="Status"><SelectField value={draft.status || "active"} onChange={(status) => set({ status })} options={[{ id: "active", label: "Active" }, { id: "paused", label: "Paused" }, { id: "stopped", label: "Stopped" }]} /></Field>
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
    </>
  );
}

function SubForm({ draft, set, hint }) {
  const oneTime = isOneTimeSub(draft.cycle);
  return (
    <>
      <Field label="Service"><TextField value={draft.name} onChange={(name) => set({ name })} placeholder="Netflix, Coursera…" /></Field>
      <div className="form-row"><Field label="Amount"><TextField type="number" value={draft.amount} onChange={(amount) => set({ amount })} /></Field><Field label="Cycle"><SelectField value={draft.cycle || "monthly"} onChange={(cycle) => set({ cycle })} options={SUB_CYCLES} /></Field></div>
      <Field label="Start date"><DateField value={draft.startDate} onChange={(startDate) => set({ startDate, lastPaid: draft.lastPaid || startDate })} /></Field>
      <p className="form-hint">{oneTime ? "One-time payment — no renewal date." : (hint || "Next due is start date plus the billing cycle.")}</p>
      <div className="form-row"><Field label="Paid on"><DateField value={draft.lastPaid} onChange={(lastPaid) => set({ lastPaid })} /></Field>{!oneTime ? <Field label="Next due"><DateField value={draft.nextDue} onChange={(nextDue) => set({ nextDue })} /></Field> : null}</div>
      <div className="form-row"><Field label="Type"><SelectField value={draft.category || "Entertainment"} onChange={(category) => set({ category })} options={SUB_CATS} /></Field><Field label="Status"><SelectField value={draft.status || "active"} onChange={(status) => set({ status })} options={[{ id: "active", label: "Active" }, { id: "paused", label: "Paused" }, { id: "stopped", label: "Stopped" }]} /></Field></div>
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
    </>
  );
}

function ExpenseForm({ draft, set, settings }) {
  const cats = settings?.categories || [];
  const subs = (settings?.subcategories || {})[draft.category || cats[0] || "Other"] || [];
  return (
    <>
      <Field label="What"><TextField value={draft.title} onChange={(title) => set({ title })} placeholder="Lunch, cab, groceries…" /></Field>
      <div className="form-row"><Field label="Amount"><TextField type="number" value={draft.amount} onChange={(amount) => set({ amount })} /></Field><Field label="Date"><DateField value={draft.date} onChange={(date) => set({ date })} /></Field></div>
      <div className="form-row"><Field label="Category"><SelectField value={draft.category || cats[0] || "Other"} onChange={(category) => set({ category, subcategory: "" })} options={cats} /></Field><Field label="Subcategory"><SelectField value={draft.subcategory || ""} onChange={(subcategory) => set({ subcategory })} options={["", ...subs]} /></Field></div>
      <Field label="Payment mode"><SelectField value={draft.paymentMode || "Cash"} onChange={(paymentMode) => set({ paymentMode })} options={settings?.paymentModes || ["Cash"]} /></Field>
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
      <p className="form-hint">Need a new category, subcategory or payment mode? Add it once in <strong>Settings</strong> and it'll show up here.</p>
    </>
  );
}

function PurchaseForm({ draft, set, hint }) {
  const returned = draft.returnStatus && draft.returnStatus !== "kept";
  return (
    <>
      <Field label="Item"><TextField value={draft.title} onChange={(title) => set({ title })} placeholder="Phone, shoes, appliance…" /></Field>
      <div className="form-row"><Field label="Amount"><TextField type="number" value={draft.amount} onChange={(amount) => set({ amount })} /></Field><Field label="Date"><DateField value={draft.date} onChange={(date) => set({ date })} /></Field></div>
      <div className="form-row"><Field label="Vendor"><TextField value={draft.vendor} onChange={(vendor) => set({ vendor })} /></Field><Field label="Warranty (years)"><TextField type="number" value={draft.warrantyYears} onChange={(warrantyYears) => set({ warrantyYears })} placeholder="e.g. 1, 2, 0.5" /></Field></div>
      <Field label="Warranty until (auto)"><DateField value={draft.warrantyUntil} readOnly onChange={() => {}} /></Field>
      <p className="form-hint">{hint || "Enter warranty years to set the expiry date automatically."}</p>
      <Field label="Return status"><SelectField value={draft.returnStatus || "kept"} onChange={(returnStatus) => set({ returnStatus })} options={[{ id: "kept", label: "Kept" }, { id: "pending", label: "Returned — refund pending" }, { id: "refunded", label: "Refunded" }]} /></Field>
      {returned ? <div className="form-row"><Field label="Return date"><DateField value={draft.returnDate} onChange={(returnDate) => set({ returnDate })} /></Field><Field label="Refund amount"><TextField type="number" value={draft.refundAmount} onChange={(refundAmount) => set({ refundAmount })} /></Field></div> : null}
      {draft.returnStatus === "refunded" ? <Field label="Refund received on"><DateField value={draft.refundDate} onChange={(refundDate) => set({ refundDate })} /></Field> : null}
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
    </>
  );
}

function DocForm({ draft, set }) {
  return (
    <>
      <div className="form-row"><Field label="Type"><SelectField value={draft.docType || "Bike Insurance"} onChange={(docType) => set({ docType })} options={DOC_TYPES} /></Field><Field label="Name / Vehicle"><TextField value={draft.name} onChange={(name) => set({ name })} placeholder="Activa 5G, Swift, My licence…" /></Field></div>
      <div className="form-row"><Field label="Policy / Document no."><TextField value={draft.number} onChange={(number) => set({ number })} /></Field><Field label="Insurer / Issuing authority"><TextField value={draft.provider} onChange={(provider) => set({ provider })} /></Field></div>
      <div className="form-row"><Field label="Premium / Cost"><TextField type="number" value={draft.amount} onChange={(amount) => set({ amount })} /></Field><Field label="Issue date"><DateField value={draft.issueDate} onChange={(issueDate) => set({ issueDate })} /></Field></div>
      <Field label="Expiry date"><DateField value={draft.expiryDate} onChange={(expiryDate) => set({ expiryDate })} /></Field>
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
    </>
  );
}

function RentalForm({ draft, set, hint }) {
  const timing = RENT_TIMINGS.find((item) => item.id === (draft.rentTiming || "upfront"));
  return (
    <>
      <Field label="Flat"><TextField value={draft.title} onChange={(title) => set({ title })} placeholder="Flat 302, Green Apartments…" /></Field>
      <div className="form-row"><Field label="Tenant"><TextField value={draft.tenant} onChange={(tenant) => set({ tenant })} /></Field><Field label="Phone"><TextField value={draft.phone} onChange={(phone) => set({ phone })} /></Field></div>
      <div className="form-row"><Field label="Monthly rent"><TextField type="number" value={draft.rentAmount} onChange={(rentAmount) => set({ rentAmount })} /></Field><Field label="Collection style"><SelectField value={draft.rentTiming || "upfront"} onChange={(rentTiming) => set({ rentTiming })} options={RENT_TIMINGS} /></Field></div>
      <p className="form-hint">{timing?.hint || ""}</p>
      <div className="form-row"><Field label="Rent due day"><TextField type="number" value={draft.dueDay || 1} onChange={(dueDay) => set({ dueDay })} /></Field><Field label="Status"><SelectField value={draft.status || "active"} onChange={(status) => set({ status })} options={[{ id: "active", label: "Rented" }, { id: "vacant", label: "Vacant" }]} /></Field></div>
      <div className="form-row"><Field label="Agreement signed"><DateField value={draft.agreementStart} onChange={(agreementStart) => set({ agreementStart })} /></Field><Field label="Agreement (months)"><TextField type="number" value={draft.agreementMonths} onChange={(agreementMonths) => set({ agreementMonths })} /></Field></div>
      <Field label="Agreement expires (auto)"><DateField value={draft.agreementEnd} readOnly onChange={() => {}} /></Field>
      <p className="form-hint">{hint || "Enter the duration in months to set the expiry date automatically."}</p>
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
    </>
  );
}

function CardForm({ draft, set, hint }) {
  return (
    <>
      <Field label="Card name"><TextField value={draft.name} onChange={(name) => set({ name })} placeholder="HDFC Regalia, SBI SimplySAVE…" /></Field>
      <div className="form-row"><Field label="Billing period start (day)"><TextField type="number" value={draft.billingStartDay || 1} onChange={(billingStartDay) => set({ billingStartDay })} /></Field><Field label="Billing period end (day)"><TextField type="number" value={draft.billingEndDay || 1} onChange={(billingEndDay) => set({ billingEndDay })} /></Field></div>
      <p className="form-hint">e.g. 19 – 18 → July 19 – Aug 18 for the August statement</p>
      <div className="form-row"><Field label="Statement day"><TextField type="number" value={draft.statementDay || 18} onChange={(statementDay) => set({ statementDay })} /></Field><Field label="Grace period (days)"><TextField type="number" value={draft.gracePeriodDays ?? 18} onChange={(gracePeriodDays) => set({ gracePeriodDays })} /></Field></div>
      <p className="form-hint">{hint || "Due date = statement + grace"}</p>
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
    </>
  );
}

function TodoForm({ draft, set }) {
  const buy = (draft.kind || "todo") === "buy";
  return (
    <>
      <Field label={buy ? "Item" : "Todo"}><TextField value={draft.title} onChange={(title) => set({ title })} /></Field>
      <div className="form-row"><Field label="List"><SelectField value={draft.kind || "todo"} onChange={(kind) => set({ kind })} options={TODO_KINDS} /></Field><Field label="When"><DateField value={draft.dueDate} onChange={(dueDate) => set({ dueDate })} /></Field></div>
      {buy ? <Field label="Estimated amount"><TextField type="number" value={draft.amount} onChange={(amount) => set({ amount })} /></Field> : null}
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
    </>
  );
}

function ReminderForm({ draft, set }) {
  return (
    <>
      <Field label="Reminder"><TextField value={draft.title} onChange={(title) => set({ title })} /></Field>
      <Field label="When"><DateField value={draft.dueDate} onChange={(dueDate) => set({ dueDate })} /></Field>
      <Field label="Notes"><AreaField value={draft.notes} onChange={(notes) => set({ notes })} /></Field>
    </>
  );
}

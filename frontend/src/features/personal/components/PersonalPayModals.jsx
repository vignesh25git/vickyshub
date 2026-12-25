import { money, monthLabel } from "../personalFormat";
import { DateField, Field, TextField } from "./PersonalFormFields";

export function PersonalBudgetModal({ draft, onChange, onClose, onSave, currency }) {
  if (!draft) return null;
  return (
    <div className="modal-backdrop show" onClick={(e) => { if (e.target.classList.contains("modal-backdrop")) onClose(); }}>
      <div className="modal">
        <h2>Budget plan · {monthLabel(draft.month)}</h2>
        <p className="form-hint">Set planned amounts per category. Leave blank to skip.</p>
        {(draft.rows || []).map((row) => (
          <div className="form-row" key={row.category} style={{ alignItems: "center", marginBottom: 8 }}>
            <div className="form-group" style={{ flex: 1, margin: 0 }}>
              <label>{row.category}</label>
              <input type="number" min="0" step="1" value={draft.values[row.category] ?? ""} placeholder="0" onChange={(e) => onChange({ ...draft, values: { ...draft.values, [row.category]: e.target.value } })} />
            </div>
            <div className="muted" style={{ minWidth: 90, textAlign: "right" }}>{money(row.actual, currency)} spent</div>
          </div>
        ))}
        <div className="modal-actions">
          <button className="btn btn-ghost" onClick={onClose}>Cancel</button>
          <button className="btn btn-primary" onClick={onSave}>Save plan</button>
        </div>
      </div>
    </div>
  );
}

export function PersonalPayModal({ draft, onChange, onClose, onSave }) {
  if (!draft) return null;
  return (
    <div className="modal-backdrop show" onClick={(e) => { if (e.target.classList.contains("modal-backdrop")) onClose(); }}>
      <div className="modal">
        <h2>{draft.title}</h2>
        <Field label="Paid on"><DateField value={draft.paidOn} onChange={(paidOn) => onChange({ ...draft, paidOn })} /></Field>
        {draft.amount != null ? <Field label="Amount"><TextField type="number" value={draft.amount} onChange={(amount) => onChange({ ...draft, amount })} /></Field> : null}
        <div className="modal-actions">
          <button className="btn btn-ghost" onClick={onClose}>Cancel</button>
          <button className="btn btn-primary" onClick={onSave}>Save</button>
        </div>
      </div>
    </div>
  );
}

export function PersonalRenewModal({ draft, onChange, onClose, onSave, onStop }) {
  if (!draft) return null;
  return (
    <div className="modal-backdrop show" onClick={(e) => { if (e.target.classList.contains("modal-backdrop")) onClose(); }}>
      <div className="modal">
        <h2>{draft.title}</h2>
        <Field label="Start date"><DateField value={draft.startDate} onChange={(startDate) => onChange({ ...draft, startDate })} /></Field>
        <Field label="Paid on"><DateField value={draft.paidOn} onChange={(paidOn) => onChange({ ...draft, paidOn })} /></Field>
        <div className="modal-actions">
          {onStop ? <button className="btn btn-ghost" onClick={onStop}>Stop</button> : null}
          <button className="btn btn-ghost" onClick={onClose}>Cancel</button>
          <button className="btn btn-primary" onClick={onSave}>Renew</button>
        </div>
      </div>
    </div>
  );
}

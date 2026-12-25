export default function LeaveActualModal({ draft, warning, onChange, onClose, onSave }) {
  if (!draft) return null;
  return (
    <div className="modal" role="dialog" aria-modal="true" aria-labelledby="modal-actual-title">
      <div className="modal-backdrop" onClick={onClose}></div>
      <div className="modal-panel">
        <header className="modal-header">
          <h2 id="modal-actual-title">{draft.id ? "Edit Leave" : "Apply Leave"}</h2>
          <button type="button" className="btn btn-icon" aria-label="Close" onClick={onClose}>×</button>
        </header>
        <form className="modal-body" onSubmit={onSave}>
          <div className="form-grid">
            <label>Date<input type="date" required value={draft.date} onChange={(e) => onChange({ ...draft, date: e.target.value })} /></label>
            <label>
              Leave Type
              <select required value={draft.type} onChange={(e) => onChange({ ...draft, type: e.target.value })}>
                <option value="CL">Casual Leave (CL)</option>
                <option value="EL">Earned Leave (EL)</option>
                <option value="SL">Sick Leave (SL)</option>
              </select>
            </label>
            <label className="check full-width">
              <input type="checkbox" checked={draft.halfDay} onChange={(e) => onChange({ ...draft, halfDay: e.target.checked })} />
              Half Day
            </label>
            <label className="full-width">
              Reason
              <textarea rows="2" placeholder="Reason for leave…" value={draft.reason} onChange={(e) => onChange({ ...draft, reason: e.target.value })} />
            </label>
          </div>
          {warning ? <p className="form-warning">{warning}</p> : null}
          <div className="form-actions">
            <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary">Save Leave</button>
          </div>
        </form>
      </div>
    </div>
  );
}

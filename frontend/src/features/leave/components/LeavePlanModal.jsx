export default function LeavePlanModal({ draft, preview, warning, onChange, onClose, onSave, onTaken, onNotTaken }) {
  if (!draft) return null;
  const analysis = preview?.analysis;
  return (
    <div className="modal" role="dialog" aria-modal="true" aria-labelledby="modal-plan-title">
      <div className="modal-backdrop" onClick={onClose}></div>
      <div className="modal-panel">
        <header className="modal-header">
          <h2 id="modal-plan-title">{draft.id ? "Edit Planned Leave" : "Plan Leave"}</h2>
          <button type="button" className="btn btn-icon" aria-label="Close" onClick={onClose}>×</button>
        </header>
        <form className="modal-body" onSubmit={onSave}>
          <div className="form-grid">
            <label>Start Date<input type="date" required value={draft.startDate} onChange={(e) => onChange({ ...draft, startDate: e.target.value })} /></label>
            <label>End Date<input type="date" required value={draft.endDate} onChange={(e) => onChange({ ...draft, endDate: e.target.value })} /></label>
            <label>
              Leave Type
              <select required value={draft.type} onChange={(e) => onChange({ ...draft, type: e.target.value })}>
                <option value="CL">Casual Leave (CL)</option>
                <option value="EL">Earned Leave (EL)</option>
                <option value="SL">Sick Leave (SL)</option>
              </select>
            </label>
            <label>
              Status
              <select required value={draft.status} onChange={(e) => onChange({ ...draft, status: e.target.value })}>
                <option value="Planned">Planned</option>
                <option value="Approved">Approved</option>
                <option value="Taken">Taken</option>
                <option value="Not Taken">Not Taken</option>
                <option value="Cancelled">Cancelled</option>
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
          <div className="calc-preview" aria-live="polite">
            <div><span>Total days</span><strong>{analysis ? analysis.total : 0}</strong></div>
            <div><span>Working days</span><strong>{analysis ? analysis.working : 0}</strong></div>
            <div><span>Holiday overlap</span><strong>{analysis ? analysis.holidayOverlap : 0}</strong></div>
            <div><span>Weekend overlap</span><strong>{analysis ? analysis.weekendOverlap : 0}</strong></div>
            <div><span>Predicted balance after</span><strong>{preview?.after == null ? "—" : `${draft.type}: ${preview.after}`}</strong></div>
          </div>
          {warning ? <p className="form-warning">{warning}</p> : null}
          <div className="form-actions form-actions-plan">
            <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
            {draft.id && draft.status !== "Not Taken" && draft.status !== "Cancelled" ? (
              <button type="button" className="btn btn-secondary" onClick={onNotTaken}>Mark Not Taken</button>
            ) : null}
            {draft.id && draft.status !== "Taken" && draft.status !== "Cancelled" ? (
              <button type="button" className="btn btn-primary" onClick={onTaken}>Mark Taken</button>
            ) : null}
            <button type="submit" className="btn btn-primary">Save Plan</button>
          </div>
        </form>
      </div>
    </div>
  );
}

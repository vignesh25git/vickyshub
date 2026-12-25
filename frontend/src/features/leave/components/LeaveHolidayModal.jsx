export default function LeaveHolidayModal({ draft, onChange, onClose, onSave }) {
  if (!draft) return null;
  return (
    <div className="modal" role="dialog" aria-modal="true" aria-labelledby="modal-holiday-title">
      <div className="modal-backdrop" onClick={onClose}></div>
      <div className="modal-panel">
        <header className="modal-header">
          <h2 id="modal-holiday-title">{draft.id ? "Edit Holiday" : "Add Holiday"}</h2>
          <button type="button" className="btn btn-icon" aria-label="Close" onClick={onClose}>×</button>
        </header>
        <form className="modal-body" onSubmit={onSave}>
          <div className="form-grid">
            <label>
              Holiday Name
              <input type="text" required maxLength="120" value={draft.name} onChange={(e) => onChange({ ...draft, name: e.target.value })} />
            </label>
            <label>
              Date
              <input type="date" required value={draft.date} onChange={(e) => onChange({ ...draft, date: e.target.value })} />
            </label>
            <label className="full-width">
              Type
              <select required value={draft.type} onChange={(e) => onChange({ ...draft, type: e.target.value })}>
                <option value="National Holiday">National Holiday</option>
                <option value="Festival">Festival</option>
                <option value="Optional Holiday">Optional Holiday</option>
                <option value="Weekend">Weekend</option>
              </select>
            </label>
          </div>
          <div className="form-actions">
            <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary">Save Holiday</button>
          </div>
        </form>
      </div>
    </div>
  );
}

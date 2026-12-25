import { formatDisplayDate } from "../leaveFormat";

export default function LeaveDayModal({ day, notes, onNotes, onClose, onHoliday, onPlan, onApply, onRemove, onSaveNotes }) {
  if (!day) return null;
  return (
    <div className="modal" role="dialog" aria-modal="true" aria-labelledby="modal-day-title">
      <div className="modal-backdrop" onClick={onClose}></div>
      <div className="modal-panel">
        <header className="modal-header">
          <h2 id="modal-day-title">Day actions</h2>
          <button type="button" className="btn btn-icon" aria-label="Close" onClick={onClose}>×</button>
        </header>
        <div className="modal-body">
          <p className="modal-date">{formatDisplayDate(day.date)}</p>
          <p className="modal-meta">{day.meta}</p>
          <label className="full-width">
            Notes
            <textarea rows="3" placeholder="Optional notes for this day…" value={notes} onChange={(e) => onNotes(e.target.value)} />
          </label>
          <div className="btn-row wrap">
            <button type="button" className="btn btn-secondary" onClick={onHoliday}>Mark as Holiday</button>
            <button type="button" className="btn btn-secondary" onClick={onPlan}>Plan Leave</button>
            <button type="button" className="btn btn-primary" onClick={onApply}>Apply Leave</button>
            <button type="button" className="btn btn-danger" disabled={!day.canRemove} onClick={onRemove}>Remove Leave</button>
            <button type="button" className="btn btn-secondary" onClick={onSaveNotes}>Save notes</button>
          </div>
        </div>
      </div>
    </div>
  );
}

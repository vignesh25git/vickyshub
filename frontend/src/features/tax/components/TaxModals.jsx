import { EARN_LABELS } from "../taxFormat";

const TOGGLE = ["basic", "hra", "special", "conveyance", "medical", "payout", "arrears", "food", "pf", "vpf", "pt", "it"];

export function TaxColsModal({ open, year, onToggle, onClose }) {
  if (!open) return null;
  return (
    <div className="modal-back show" onClick={onClose}>
      <div className="modal" role="dialog" aria-modal="true" style={{ width: "min(560px,100%)" }} onClick={(e) => e.stopPropagation()}>
        <div className="modal-h"><span>Configure earnings columns</span><button type="button" className="btn btn-g" onClick={onClose}>Close</button></div>
        <div className="modal-b">
          {TOGGLE.map((key) => (
            <label key={key} className="hint" style={{ display: "flex", gap: 8, alignItems: "center", marginBottom: 8 }}>
              <input type="checkbox" checked={year.earnCols ? year.earnCols[key] !== false : true} onChange={(e) => onToggle(key, e.target.checked)} />
              {EARN_LABELS[key]}
            </label>
          ))}
        </div>
        <div className="modal-f"><button type="button" className="btn btn-p" onClick={onClose}>Done</button></div>
      </div>
    </div>
  );
}

export function TaxHeader({ board, fy, viewTitle, viewSub, onFy, onRegime }) {
  return (
    <div className="page-head">
      <div>
        <h1>{viewTitle}</h1>
        <p className="sub">{board?.cfg?.label || viewSub} · switch year anytime — each year keeps its own tables</p>
      </div>
      <div className="toolbar">
        <select value={fy} onChange={(e) => onFy(e.target.value)}>
          {Object.entries(board?.yearLabels || {}).map(([key, label]) => <option key={key} value={key}>{label}</option>)}
        </select>
        <div className="seg">
          <button type="button" className={board?.year?.regime === "new" ? "on" : ""} onClick={() => onRegime("new")}>New regime</button>
          <button type="button" className={board?.year?.regime === "old" ? "on" : ""} onClick={() => onRegime("old")}>Old regime</button>
        </div>
      </div>
    </div>
  );
}

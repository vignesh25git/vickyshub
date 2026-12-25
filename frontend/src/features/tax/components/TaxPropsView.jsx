import { money } from "../taxFormat";

export default function TaxPropsView({ board, onAdd, onCopy, onToggle, onView, onEdit, onDelete }) {
  const rows = board.properties || [];
  return (
    <section className="view active">
      <div className="toolbar">
        <button className="btn btn-p" onClick={onAdd}>+ Add property</button>
        {board.copyPropsFrom ? <button type="button" className="btn btn-g" onClick={onCopy}>Copy properties from {board.copyPropsFrom}</button> : null}
      </div>
      <div className="card scroll">
        <div className="card-b" style={{ borderBottom: "1px solid var(--border)" }}>
          <div className="row" style={{ display: "flex", justifyContent: "space-between", gap: 12, padding: "4px 0" }}><span>Properties in calculation</span><strong>{board.propsInCalc} of {rows.length}</strong></div>
          <div className="row" style={{ display: "flex", justifyContent: "space-between", gap: 12, padding: "4px 0" }}><span>Home-loan principal → 80C</span><strong>{money(board.propsPrincipal)}</strong></div>
          <div className="row" style={{ display: "flex", justifyContent: "space-between", gap: 12, padding: "4px 0" }}><span>House property (old regime, after ₹2 lakh loss cap)</span><strong>{money(board.hpOld)}</strong></div>
          <div className="row" style={{ display: "flex", justifyContent: "space-between", gap: 12, padding: "4px 0" }}><span>House property (new regime)</span><strong>{money(board.hpNew)}</strong></div>
        </div>
        {!rows.length ? <div className="card-b hint">Add each house separately. + Add property opens a popup. Saved houses sit on one line — View, Edit or Remove from there.</div> : rows.map((row, index) => (
          <div key={row.property.id || index} className={"prop-row" + (row.inCalc ? "" : " off")}>
            <div><strong>{row.property.name || ("Property " + (index + 1))}</strong><div className="hint">{row.detail}</div></div>
            <div>{row.kindLabel}</div>
            <div className="num">{money(row.netOld)}</div>
            <label className="switch">
              <input type="checkbox" checked={!!row.inCalc} onChange={(e) => onToggle(row.property, e.target.checked)} />
              <span className="switch-ui" />
              <span className="hint">{row.inCalc ? "In calc" : "Off"}</span>
            </label>
            <div className="prop-actions">
              <button type="button" className="btn btn-g" onClick={() => onView(row)}>View</button>
              <button type="button" className="btn btn-g" onClick={() => onEdit(row)}>Edit</button>
              <button type="button" className="btn btn-g" onClick={() => onDelete(row.property)}>Remove</button>
            </div>
          </div>
        ))}
        <div className="card-b hint">Let-out: rent − municipal tax − 30% standard deduction − that house’s interest. Self-occupied: interest only (old regime, ₹2 lakh cap). Principal goes to 80C. New regime: no self-occupied interest and no house-property loss vs salary.</div>
      </div>
    </section>
  );
}

export function TaxPropModal({ draft, onChange, onClose, onSave }) {
  if (!draft) return null;
  const readonly = draft.mode === "view";
  const p = draft.property;
  const set = (patch) => onChange({ ...draft, property: { ...p, ...patch } });
  return (
    <div className="modal-back show" onClick={onClose}>
      <div className="modal" role="dialog" aria-modal="true" onClick={(e) => e.stopPropagation()}>
        <div className="modal-h"><span>{draft.property.id ? (readonly ? "View property" : "Edit property") : "Add property"}</span><button type="button" className="btn btn-g" onClick={onClose}>Close</button></div>
        <div className="modal-b">
          <div className="prop-grid">
            <div><label className="hint">Name</label><input value={p.name || ""} disabled={readonly} style={{ textAlign: "left", width: "100%", maxWidth: "none" }} onChange={(e) => set({ name: e.target.value })} /></div>
            <div><label className="hint">Use</label><select value={p.type || "let"} disabled={readonly} style={{ width: "100%" }} onChange={(e) => set({ type: e.target.value })}><option value="self">Self-occupied</option><option value="let">Let-out</option></select></div>
            <div><label className="hint">In tax calculation</label><label className="switch" style={{ marginTop: 8 }}><input type="checkbox" checked={p.inCalc !== false} disabled={readonly} onChange={(e) => set({ inCalc: e.target.checked })} /><span className="switch-ui" /></label></div>
            <div><label className="hint">Annual rent received</label><input value={p.rent || 0} disabled={readonly || p.type === "self"} onChange={(e) => set({ rent: e.target.value })} /></div>
            <div><label className="hint">Municipal tax</label><input value={p.muni || 0} disabled={readonly} onChange={(e) => set({ muni: e.target.value })} /></div>
            <div style={{ display: "flex", alignItems: "flex-end", paddingBottom: 8 }}><label className="hint" style={{ display: "flex", gap: 8, alignItems: "center" }}><input type="checkbox" checked={!!p.hasLoan} disabled={readonly} onChange={(e) => set({ hasLoan: e.target.checked })} /> Home loan on this property</label></div>
            <div><label className="hint">Interest paid this year (Sec 24b)</label><input value={p.interest || 0} disabled={readonly || !p.hasLoan} onChange={(e) => set({ interest: e.target.value })} /></div>
            <div><label className="hint">Principal repaid this year (80C)</label><input value={p.principal || 0} disabled={readonly || !p.hasLoan} onChange={(e) => set({ principal: e.target.value })} /></div>
            <div><label className="hint">Net for this house (old regime)</label><div className="num" style={{ padding: "8px 0", fontWeight: 600 }}>{money(draft.netOld)}</div></div>
          </div>
        </div>
        <div className="modal-f">
          {readonly ? <button type="button" className="btn btn-p" onClick={() => onChange({ ...draft, mode: "edit" })}>Edit</button> : <button type="button" className="btn btn-p" onClick={onSave}>Save</button>}
          <button type="button" className="btn btn-g" onClick={onClose}>{readonly ? "Close" : "Cancel"}</button>
        </div>
      </div>
    </div>
  );
}

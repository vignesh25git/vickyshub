import { MONTHS, money } from "../taxFormat";
import { TaxRow, TaxStat } from "./TaxBits";
import { SlabCard } from "./TaxDetailsView";

export function TaxTakeHomeView({ board, year, onMonth, onPt }) {
  const slip = board.takeHome;
  return (
    <section className="view active">
      <div className="toolbar">
        <label className="hint">Payslip month</label>
        <select value={slip.monthIndex} onChange={(e) => onMonth(Number(e.target.value))}>{MONTHS.map((name, i) => <option key={name} value={i}>{name}</option>)}</select>
        <label className="switch pt-toggle" title="When ON, professional tax is reduced from taxable income in the tax calculation">
          <input type="checkbox" checked={!!slip.ptOn} onChange={(e) => onPt(e.target.checked)} /><span className="switch-ui" /><span className="hint">Deduct Profession tax from taxable income</span>
        </label>
      </div>
      <div className="card">
        <div className="card-h">{slip.title}</div>
        <div className="card-b">
          <div className="slip-grid">
            <div className="card">
              <div className="slip-head"><span className="slip-dot" style={{ background: "var(--green)" }} /><div className="slip-head-txt"><div className="t">Earnings</div><div className="s">(A) {slip.paid ? "what was credited" : "what gets credited"}</div></div></div>
              <div className="slip-body"><div className="slip-rows">{(slip.earnings || []).map((row) => <div className="slip-row" key={row.label}><span>{row.label}</span><span className="amt">{money(row.amount)}</span></div>)}</div>
                <div className="slip-total"><span>Total earnings</span><span>{money(slip.earnTotal)}</span></div></div>
            </div>
            <div className="card">
              <div className="slip-head"><span className="slip-dot" style={{ background: "var(--amber)" }} /><div className="slip-head-txt"><div className="t">Deductions</div><div className="s">(B) {slip.paid ? "taken off before payout" : "to be taken off before payout"}</div></div></div>
              <div className="slip-body"><div className="slip-rows">{(slip.deductions || []).map((row) => <div className="slip-row" key={row.label}><span>{row.label}</span><span className="amt">{money(row.amount)}</span></div>)}</div>
                <div className="slip-total"><span>Total deductions</span><span>{money(slip.dedTotal)}</span></div></div>
            </div>
          </div>
          <div className="slip-net">
            <div><div className="lbl">{slip.paid ? "Net salary credited" : "Expected net salary"} — (A) − (B)</div><div className="val">{money(slip.net)}</div></div>
            <div className="sub">{money(slip.earnTotal)} earned − {money(slip.dedTotal)} deducted</div>
          </div>
        </div>
        <p className="hint" style={{ padding: "0 16px 16px" }}>Profession tax is the Prof. Tax you typed on Earnings for this month (August can be ₹1,250 and other months ₹0). The switch above only controls whether it is reduced from taxable income in the tax calculation — {slip.ptOn ? "it is ON now." : "it is OFF now (tax is calculated as if your office has not considered it yet)."} If this month has no TDS yet, the planned TDS figure (from the office / salary-only view) is used so take-home is expected, not zero tax.</p>
      </div>
    </section>
  );
}

export function TaxFilingView({ board, onViewTax }) {
  const f = board.filing;
  const r = board.compute;
  return (
    <section className="view active">
      <p className="note-bar">Office TDS is on salary only. Property rent / loan is not in Form 16. This page splits remaining tax the way payroll sees it vs what you actually owe when you file.</p>
      <div className="grid-3">
        <TaxStat label="Without property (office / Form 16)" value={Math.max(0, f.remainOffice)} mini={f.remainOffice >= 0 ? "TDS still needed on salary" : "Salary TDS already exceeds salary tax by " + money(-f.remainOffice)} />
        <TaxStat label="With property (what ITR will show)" value={Math.max(0, f.remainItr)} mini={f.remainItr >= 0 ? "Still to pay after TDS + advance tax" : "Refund vs TDS + advance " + money(-f.remainItr)} />
        <TaxStat label={f.extra >= 0 ? "Extra to pay when you file" : "ITR tax lower than Form 16"} value={Math.abs(f.extra)} mini={"Balance on ITR " + money(f.remainItr) + " − balance on office " + money(f.remainOffice)} win />
      </div>
      <div className="grid-2" style={{ marginTop: 16 }}>
        <div className="card"><div className="card-h" style={{ display: "flex", justifyContent: "space-between", alignItems: "center", gap: 8 }}>Office view — salary only <button type="button" className="btn btn-g" onClick={() => onViewTax("office")}>View</button></div><div className="card-b ledger">
          <TaxRow label="Total income (no property)" value={r.office.ti} />
          <TaxRow label="House property" value={0} />
          <TaxRow label="Home-loan principal in 80C" value={0} />
          <TaxRow label="Tax (office / Form 16)" value={r.office.total} bold />
          <TaxRow label="TDS already cut at office" value={f.tds} />
          <TaxRow label={f.remainOffice >= 0 ? "TDS remaining (salary story)" : "Excess TDS vs salary tax"} value={Math.abs(f.remainOffice)} bold />
          {board.officeTds.next ? <TaxRow label={"Planned TDS for " + board.officeTds.next} value={Math.max(0, board.officeTds.planned)} bold /> : null}
        </div></div>
        <div className="card"><div className="card-h" style={{ display: "flex", justifyContent: "space-between", alignItems: "center", gap: 8 }}>ITR view — salary + both properties <button type="button" className="btn btn-g" onClick={() => onViewTax("itr")}>View</button></div><div className="card-b ledger">
          <TaxRow label="Total income (with property)" value={r.used.ti} />
          <TaxRow label="House property in computation" value={r.used.hp} />
          <TaxRow label="Other income (interest, dividends, other STCG)" value={r.used.otherInc} />
          <TaxRow label="Tax on ITR" value={r.used.total} bold />
          <TaxRow label="TDS already cut at office" value={f.tds} />
          <TaxRow label="Advance tax already paid" value={f.advance} />
          <TaxRow label={f.remainItr >= 0 ? "Balance on ITR after TDS + advance" : "Refund on ITR"} value={Math.abs(f.remainItr)} bold />
          <TaxRow label={f.extra >= 0 ? "Additional tax vs Form 16" : "Saving vs Form 16"} value={Math.abs(f.extra)} bold />
        </div></div>
        <p className="hint" style={{ gridColumn: "1/-1" }}>Office never tds’s rental income, home-loan interest, dividends or capital gains. If ITR tax is higher, that gap is what you pay while filing. New / Old regime buttons at the top apply to both columns.</p>
      </div>
    </section>
  );
}

export function TaxSlabsView({ board, editing, onEdit, onAddYear, onDeleteYear, onSlab, onCfg, onRebate }) {
  const cfg = board.cfg;
  return (
    <section className="view active">
      <div className="toolbar">
        <button type="button" className="btn btn-p" onClick={onEdit}>{editing ? "Done" : "Edit slabs"}</button>
        <button type="button" className="btn btn-g" onClick={onAddYear}>Add next financial year</button>
        {board.extraYear ? <button type="button" className="btn btn-g" onClick={onDeleteYear}>Delete this year</button> : null}
      </div>
      <p className="hint" style={{ marginBottom: 12 }}>{board.extraYear ? "This year was added by you. Edit slabs after clicking Edit. Delete this year removes it from the FY list (built-in years cannot be deleted)." : "Tables stay read-only until you click Edit slabs. After Budget, add the next year, click Edit, change the rates."}</p>
      <div className="grid-2">
        {editing ? <EditSlabs title="New regime" which="new" slabs={cfg.newSlabs} std={cfg.stdNew} rebate={cfg.rebateNew} onSlab={onSlab} onCfg={onCfg} onRebate={onRebate} /> : <ReadSlabs title="New regime" rows={cfg.newSlabRows} std={cfg.stdNew} rebate={cfg.rebateNew} />}
        {editing ? <EditSlabs title="Old regime (below 60)" which="old" slabs={cfg.oldSlabs} std={cfg.stdOld} rebate={cfg.rebateOld} onSlab={onSlab} onCfg={onCfg} onRebate={onRebate} /> : <ReadSlabs title="Old regime (below 60)" rows={cfg.oldSlabRows} std={cfg.stdOld} rebate={cfg.rebateOld} />}
      </div>
    </section>
  );
}

function ReadSlabs({ title, rows, std, rebate }) {
  return (
    <div className="card"><div className="card-h">{title}</div><div className="card-b">
      <table className="ded"><thead><tr><th>Income</th><th>Rate</th></tr></thead><tbody>{(rows || []).map((row) => <tr key={row.range}><td>{row.range}</td><td className="num">{Math.round((row.rate || 0) * 100)}%</td></tr>)}</tbody></table>
      <p className="hint" style={{ marginTop: 10 }}>Std deduction {money(std)}. 87A {money(rebate?.max)} if taxable ≤ {money(rebate?.limit)}.</p>
    </div></div>
  );
}

function EditSlabs({ title, which, slabs, std, rebate, onSlab, onCfg, onRebate }) {
  return (
    <div className="card"><div className="card-h">{title}</div><div className="card-b">
      <table className="ded"><thead><tr><th>From</th><th>Up to</th><th>Rate %</th></tr></thead>
        <tbody>{(slabs || []).map((slab, i) => (
          <tr key={i}>
            <td className="num">{money(i ? (slabs[i - 1].upto || 0) + 1 : 0)} –</td>
            <td>{slab.upto == null ? <span className="hint">and above</span> : <input value={slab.upto} onChange={(e) => onSlab(which, i, "upto", e.target.value)} />}</td>
            <td><input value={Math.round((slab.rate || 0) * 100)} onChange={(e) => onSlab(which, i, "rate", e.target.value)} /></td>
          </tr>
        ))}</tbody>
      </table>
      <div className="ledger" style={{ marginTop: 12 }}>
        <div className="row"><span>Standard deduction</span><input value={std} onChange={(e) => onCfg(which === "new" ? "stdNew" : "stdOld", e.target.value)} /></div>
        <div className="row"><span>87A rebate max</span><input value={rebate?.max || 0} onChange={(e) => onRebate(which, "max", e.target.value)} /></div>
        <div className="row"><span>87A if taxable income ≤</span><input value={rebate?.limit || 0} onChange={(e) => onRebate(which, "limit", e.target.value)} /></div>
      </div>
    </div></div>
  );
}

export function TaxFilingModal({ kind, board, onClose }) {
  if (!kind) return null;
  const pack = kind === "office" ? board.compute.office : board.compute.used;
  const slabs = board.year.regime === "new" ? board.cfg.newSlabRows : board.cfg.oldSlabRows;
  const label = board.year.regime === "new" ? "New regime" : "Old regime";
  return (
    <div className="modal-back show" onClick={onClose}>
      <div className="modal" role="dialog" aria-modal="true" onClick={(e) => e.stopPropagation()}>
        <div className="modal-h"><span>{kind === "office" ? label + " — office / salary only" : label + " — ITR (salary + properties)"}</span><button type="button" className="btn btn-g" onClick={onClose}>Close</button></div>
        <div className="modal-b">
          <p className="hint" style={{ marginBottom: 12 }}>{kind === "office" ? "Office total income (salary only — no property, dividends or capital gains)." : "ITR total income (salary + properties, other income, dividends in slabs). Special-rate capital gains tax is extra, after slabs."}</p>
          <SlabCard pack={pack} slabs={slabs} />
          <div className="ledger" style={{ marginTop: 12 }}>
            <TaxRow label="Tax on total income (slabs)" value={pack.tax} bold />
            <TaxRow label="Less 87A rebate" value={pack.rebateAmt} />
            {kind !== "office" && pack.cg?.special ? <><TaxRow label="Tax on equity STCG (111A)" value={pack.cg.eqSt} /><TaxRow label="Tax on equity LTCG (112A)" value={pack.cg.eqLt} /><TaxRow label="Tax on other LTCG" value={pack.cg.otLt} /></> : null}
            <TaxRow label="Health & education cess" value={pack.cess} />
            <TaxRow label={kind === "office" ? "Tax (office / Form 16)" : "Tax on ITR"} value={pack.total} bold />
          </div>
        </div>
        <div className="modal-f"><button type="button" className="btn btn-g" onClick={onClose}>Close</button></div>
      </div>
    </div>
  );
}

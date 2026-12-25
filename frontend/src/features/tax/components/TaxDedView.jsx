import { C80, CCD, VIA } from "../taxFormat";

function DedTable({ keys, store, year, board, hasPe, onDed }) {
  const lockedA = (key, row) => {
    if (store !== "c80") return row.a || 0;
    if (key === "pf") return board.compute.t.pf;
    if (key === "vpf") return board.compute.t.vpf;
    if (key === "hlPrincipal") return board.propsPrincipal;
    return row.a || 0;
  };
  return (
    <table className="ded">
      <thead><tr><th>Investment type</th><th>Actuals (A)</th>{hasPe ? <th>Prev. employment (PE)</th> : null}<th>Declaration (D)</th><th>(A)+(D){hasPe ? "+(PE)" : ""}</th></tr></thead>
      <tbody>
        {keys.map(([key, label]) => {
          const row = year[store]?.[key] || { a: 0, d: 0, pe: 0 };
          const actual = lockedA(key, row);
          const sum = Number(actual || 0) + Number(row.d || 0) + Number(row.pe || 0);
          const lock = store === "c80" && (key === "pf" || key === "vpf" || key === "hlPrincipal");
          return (
            <tr key={key}>
              <td>{label}</td>
              <td><input value={actual || 0} readOnly={lock} onChange={(e) => onDed(store, key, "a", e.target.value)} /></td>
              {hasPe ? <td><input value={row.pe || 0} onChange={(e) => onDed(store, key, "pe", e.target.value)} /></td> : null}
              <td><input value={row.d || 0} onChange={(e) => onDed(store, key, "d", e.target.value)} /></td>
              <td className="num">{sum.toLocaleString("en-IN")}</td>
            </tr>
          );
        })}
      </tbody>
    </table>
  );
}

export default function TaxDedView({ board, year, tab, onTab, onDed, onExtra, onYear }) {
  const extra = year.extra || {};
  const profTax = year.ptDeduct === false ? 0 : board.compute.t.pt;
  return (
    <section className="view active">
      <div className="sub-tabs">
        {[["c80", "Sec 80C"], ["via", "Chapter VI-A"], ["ccd", "Sec 80CCD"], ["extra", "Additional information"]].map(([id, label]) => (
          <button key={id} type="button" className={"sub-tab" + (tab === id ? " active" : "")} onClick={() => onTab(id)}>{label}</button>
        ))}
      </div>
      {tab === "c80" ? <div className="card scroll"><div className="card-h">Deductions from income — Sec 80C</div><DedTable keys={C80} store="c80" year={year} board={board} onDed={onDed} /></div> : null}
      {tab === "via" ? <div className="card scroll"><div className="card-h">Deductions from income — Chapter VI-A</div><DedTable keys={VIA} store="via" year={year} board={board} hasPe onDed={onDed} /></div> : null}
      {tab === "ccd" ? <div className="card scroll"><div className="card-h">Deductions from income — Sec 80CCD</div><DedTable keys={CCD} store="ccd" year={year} board={board} hasPe onDed={onDed} /></div> : null}
      {tab === "extra" ? (
        <div className="card"><div className="card-h">Additional information</div><div className="card-b ledger">
          {[["rentPaid", "Rent paid (HRA)"], ["eduLoan", "Education loan interest (80E)"], ["donation", "Donation (80G)"], ["houseLoanPrev", "House loan principal — previous employment (80C, ITR only)"], ["profTax", "Professional tax"]].map(([key, label]) => (
            <div className="row" key={key}><span>{label}{key === "profTax" ? <small>Sum of Prof. Tax on Earnings — type it on the month (e.g. August ₹1,250)</small> : null}</span><input value={key === "profTax" ? (profTax || 0) : (extra[key] || 0)} readOnly={key === "profTax"} onChange={(e) => onExtra(key, e.target.value)} /></div>
          ))}
          <div className="row"><span>Employer name for TDS line</span><input type="text" value={year.employer || ""} style={{ width: 160 }} onChange={(e) => onYear("employer", e.target.value)} /></div>
          <label className="hint" style={{ display: "flex", gap: 8, alignItems: "center", marginTop: 8 }}><input type="checkbox" checked={!!year.metro} onChange={(e) => onYear("metro", e.target.checked)} /> Metro city (HRA 50% of basic)</label>
        </div></div>
      ) : null}
    </section>
  );
}

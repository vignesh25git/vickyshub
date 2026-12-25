import { DEF_COMP, numText } from "../taxFormat";

export default function TaxDefView({ board, year, onDef, onFood, onApply, onCopy, canCopy }) {
  const pkg = board.definition;
  return (
    <section className="view active">
      <div className="toolbar">
        <button className="btn btn-p" onClick={onApply}>Apply to months without TDS</button>
        {canCopy ? <button type="button" className="btn btn-g" onClick={onCopy}>Copy from previous year</button> : null}
      </div>
      <div className="card">
        <div className="card-h">Earning definition — monthly and annual</div>
        <table className="ded def">
          <thead><tr><th>Components</th><th>Monthly</th><th>Annual</th><th>Comments</th></tr></thead>
          <tbody>
            {DEF_COMP.map(([key, label]) => {
              const row = year.def?.[key] || { monthly: 0, annual: 0, comment: "" };
              return (
                <tr key={key}>
                  <td>{label}</td>
                  <td><input value={row.monthly || 0} onChange={(e) => onDef(key, "monthly", e.target.value)} /></td>
                  <td><input value={row.annual || 0} onChange={(e) => onDef(key, "annual", e.target.value)} /></td>
                  <td><input className="comment" value={row.comment || ""} onChange={(e) => onDef(key, "comment", e.target.value)} /></td>
                </tr>
              );
            })}
            <tr className="tot"><td>Gross for tax</td><td className="num">{numText(pkg.taxGrossM)}</td><td className="num">{numText(pkg.taxGrossA)}</td><td className="hint">{pkg.taxGrossHint}</td></tr>
            <tr className="tot"><td>PF + VPF</td><td className="num">{numText(pkg.pfM)}</td><td className="num">{numText(pkg.pfA)}</td><td className="hint">Employee deductions (80C). Counted once inside CTC.</td></tr>
            <tr className="tot"><td>Gross compensation</td><td className="num">{numText(pkg.grossCompM)}</td><td className="num">{numText(pkg.grossCompA)}</td><td className="hint">Basic + HRA + allowances + PF. Food card and incentive not in this total.</td></tr>
            <tr className="tot"><td>CTC / total compensation</td><td className="num">{numText((pkg.ctc || 0) / 12)}</td><td className="num">{numText(pkg.ctc)}</td><td className="hint">Gross compensation + incentive {numText(pkg.incentive)}. Tax does not use this bonus until you enter it on Earnings.</td></tr>
          </tbody>
        </table>
        <label className="hint" style={{ display: "flex", gap: 8, alignItems: "flex-start", padding: "14px 16px" }}>
          <input type="checkbox" checked={!!year.foodAddToGross} onChange={(e) => onFood(e.target.checked)} style={{ marginTop: 3 }} />
          <span>Add food on top of Basic / HRA / Special (only if it is a extra payslip line). Leave unchecked if ₹8,800 was already inside special allowance — then we only apply the exemption, and tax comes down.</span>
        </label>
      </div>
      <p className="hint" style={{ marginTop: 12 }}>Type monthly or annual (the other fills as ×12 / ÷12). Changes apply only to Earnings months where Income Tax is still 0. Months that already have TDS keep their old salary figures (those payslips are locked). Food exemption: ₹200 per meal from FY 2026–27 (₹8,800/month if 2 meals × 22 days) under both regimes. Anything above the cap stays taxable.</p>
    </section>
  );
}

import { EARN_GROUPS, EARN_KEYS, EARN_LABELS, MONTHS, colOn, money, numText } from "../taxFormat";

export default function TaxEarnView({ board, year, onMonth, onCols }) {
  const t = board.compute.t;
  const p = board.officeTds;
  const visible = (key) => {
    if (key === "hraEx") return colOn(year, "hra");
    if (key === "foodEx") return colOn(year, "food");
    return colOn(year, key);
  };
  const groups = EARN_GROUPS.map((g) => ({ ...g, keys: g.keys.filter(visible) })).filter((g) => g.keys.length);
  const keys = EARN_KEYS.filter(visible);
  const start = new Set(groups.map((g) => g.keys[0]));
  const parts = [["basic", "Basic"], ["hra", "HRA"], ["special", "Special Allowance"], ["conveyance", "Conveyance"], ["medical", "Medical"], ["payout", "Special Payout"], ["arrears", "Arrears"]]
    .filter(([key]) => t[key] > 0).map(([key, label]) => `${label} ${money(t[key])}`);
  if (year.foodAddToGross && t.food > 0) parts.push("Food " + money(t.food));
  return (
    <section className="view active">
      <div className="card" style={{ marginBottom: 12, padding: "14px 16px" }}>
        {p.next ? <><strong>For {p.next}:</strong> enter {money(Math.max(0, p.planned))} TDS <span className="hint">({p.lastName ? "TDS till " + p.lastName : "no TDS yet"} · remaining {money(p.remain)} ÷ {p.leftMonths} remaining months). Type it in the Income Tax column yourself.</span></> : <span className="hint">TDS is entered for all 12 months. Recovered {money(p.recovered)}.</span>}
        {" "}<span className="hint">Months with TDS are locked — My definition only updates rows where Income Tax is 0.</span>
      </div>
      <div className="card" style={{ marginBottom: 12, padding: "14px 16px" }}>
        {parts.length ? <><strong>Gross for tax {money(t.gross)}</strong> = {parts.join(" + ")}.<span className="hint">{year.foodAddToGross ? "" : ` Food ${money(t.food)} is not in this total (already inside salary — exemption only).`} Provident Fund, VPF, professional tax and TDS are deductions, not part of gross.</span></> : <span className="hint">Gross for tax is ₹0 — fill Basic / HRA / allowances on the months below (or My definition).</span>}
      </div>
      <div className="card scroll">
        <div className="card-h" style={{ display: "flex", justifyContent: "space-between", alignItems: "center", gap: 8 }}>Salary details (₹) <button type="button" className="btn btn-g" onClick={onCols}>⚙ Columns</button></div>
        <table className="data">
          <thead>
            <tr className="grp"><th className="g-blank" rowSpan="2">Month</th>{groups.map((g) => <th key={g.cls} className={g.cls + " g-start"} colSpan={g.keys.length}>{g.label}</th>)}</tr>
            <tr className="lbl">{groups.map((g) => g.keys.map((key, i) => <th key={key} className={i === 0 ? "g-start" : ""}>{EARN_LABELS[key]}</th>))}</tr>
          </thead>
          <tbody>
            {MONTHS.map((name, index) => {
              const month = (board.compute.months && board.compute.months[index]) || year.months[index] || {};
              const locked = Number(month.it) > 0;
              return (
                <tr key={name} className={locked ? "locked" : ""}>
                  <td><div className="month-cell">{name}{locked ? <span className="locked-badge" title="My definition will not overwrite this row">TDS set</span> : null}</div></td>
                  {keys.map((key) => (
                    <td key={key} className={start.has(key) ? "g-start" : ""}>
                      <input value={month[key] || 0} readOnly={key === "hraEx" || key === "foodEx"} onChange={(e) => onMonth(index, key, e.target.value)} />
                    </td>
                  ))}
                </tr>
              );
            })}
            <tr className="tot"><td>TOTAL</td>{keys.map((key) => <td key={key} className={"num" + (start.has(key) ? " g-start" : "")}>{numText(t[key])}</td>)}</tr>
          </tbody>
        </table>
      </div>
    </section>
  );
}

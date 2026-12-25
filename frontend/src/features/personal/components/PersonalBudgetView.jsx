import { money, monthLabel } from "../personalFormat";
import { EmptyTable } from "./PersonalActions";

export default function PersonalBudgetView({ budget, month, onMonth, onEdit, currency }) {
  const planned = Number(budget?.plannedTotal) || 0;
  const actual = Number(budget?.actualTotal) || 0;
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Budget Plan</h1><p>Planned vs actual spending by category</p></div>
        <button className="btn btn-primary" onClick={onEdit}>Edit plan</button>
      </div>
      <div className="filters"><input type="month" value={month} onChange={(e) => onMonth(e.target.value)} /></div>
      <div className="grid grid-3" style={{ marginBottom: 16 }}>
        <div className="card stat-card"><div className="label">Planned</div><div className="value">{money(planned, currency)}</div><div className="sub">{monthLabel(month)}</div></div>
        <div className={"card stat-card" + (actual > planned && planned > 0 ? " alert" : "")}>
          <div className="label">Actual</div>
          <div className="value">{money(actual, currency)}</div>
          <div className="sub">{actual > planned && planned > 0 ? money(actual - planned, currency) + " over" : planned > actual ? money(planned - actual, currency) + " under" : "on track"}</div>
        </div>
        <div className={"card stat-card" + (budget?.overCount ? " alert" : "")}><div className="label">Over budget</div><div className="value">{budget?.overCount || 0}</div><div className="sub">categories</div></div>
      </div>
      <div className="card">
        <EmptyTable empty="No categories yet — add a plan or log expenses">
          {(budget?.rows || []).length ? (
            <table>
              <thead><tr><th>Category</th><th>Planned</th><th>Actual</th><th>Variance</th><th>Used</th></tr></thead>
              <tbody>
                {budget.rows.map((row) => (
                  <tr key={row.category}>
                    <td><strong>{row.category}</strong></td>
                    <td className="amount">{Number(row.planned) ? money(row.planned, currency) : <span className="muted">—</span>}</td>
                    <td className="amount amount-out">{money(row.actual, currency)}</td>
                    <td className={"amount" + (row.over ? " amount-out" : "")}>{Number(row.planned) ? `${Number(row.variance) > 0 ? "+" : ""}${money(row.variance, currency)}` : "—"}</td>
                    <td>{Number(row.planned) ? <span className={"pill " + (row.over ? "pill-low" : row.usedPct >= 90 ? "pill-warn" : "pill-ok")}>{row.usedPct}%</span> : <span className="muted">—</span>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : null}
        </EmptyTable>
      </div>
    </section>
  );
}

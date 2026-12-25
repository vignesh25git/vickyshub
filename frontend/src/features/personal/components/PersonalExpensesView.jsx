import { formatDate, money } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";
import { HBars } from "./PersonalCharts";

export default function PersonalExpensesView({ board, month, cat, sub, mode, onMonth, onCat, onSub, onMode, onAdd, onEdit, onDelete, currency }) {
  const expenses = board?.expenses || {};
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Expenses</h1><p>Day-to-day spending</p></div>
        <button className="btn btn-primary" onClick={onAdd}>+ Add Expense</button>
      </div>
      <div className="filters">
        <input type="month" value={month} onChange={(e) => onMonth(e.target.value)} />
        <select value={cat} onChange={(e) => onCat(e.target.value)}>
          <option value="">All categories</option>
          {(expenses.categories || []).map((item) => <option key={item}>{item}</option>)}
        </select>
        <select value={sub} onChange={(e) => onSub(e.target.value)} disabled={!(expenses.subcategories || []).length}>
          <option value="">All subcategories</option>
          {(expenses.subcategories || []).map((item) => <option key={item}>{item}</option>)}
        </select>
        <select value={mode} onChange={(e) => onMode(e.target.value)}>
          <option value="">All payment modes</option>
          {(expenses.modes || []).map((item) => <option key={item}>{item}</option>)}
        </select>
      </div>
      <div className="grid grid-3" style={{ marginBottom: 16 }}>
        <div className="card stat-card"><div className="label">Month total</div><div className="value">{money(expenses.total, currency)}</div><div className="sub">{expenses.count || 0} entries{cat || sub || mode ? " · filtered" : ""}</div></div>
        <div className="card stat-card"><div className="label">Top category</div><div className="value" style={{ fontSize: 20 }}>{expenses.topCategory || "—"}</div><div className="sub">{expenses.topCategory ? money(expenses.topCategoryAmount, currency) : ""}</div></div>
        <div className="card stat-card"><div className="label">Top payment mode</div><div className="value" style={{ fontSize: 20 }}>{expenses.topMode || "—"}</div><div className="sub">{expenses.topMode ? money(expenses.topModeAmount, currency) : ""}</div></div>
      </div>
      {(expenses.byMode || []).length ? (
        <div className="card" style={{ marginBottom: 16 }}>
          <h3 className="section-title" style={{ margin: "0 0 12px" }}>Spend by payment mode</h3>
          <HBars items={expenses.byMode} total={Number(expenses.total) || 0} currency={currency} />
        </div>
      ) : null}
      <div className="card">
        <EmptyTable empty="No expenses in this month">
          {(expenses.rows || []).length ? (
            <table>
              <thead><tr><th>Date</th><th>Category</th><th>Subcategory</th><th>What</th><th>Mode</th><th>Amount</th><th></th></tr></thead>
              <tbody>
                {expenses.rows.map((row) => (
                  <tr key={row.id}>
                    <td>{formatDate(row.date)}</td>
                    <td><span className="pill pill-info">{row.category || "Other"}</span></td>
                    <td>{row.subcategory || <span className="muted">—</span>}</td>
                    <td><strong>{row.title}</strong></td>
                    <td>{row.paymentMode ? <span className="pill pill-muted">{row.paymentMode}</span> : <span className="muted">—</span>}</td>
                    <td className="amount amount-out">{money(row.amount, currency)}</td>
                    <PersonalActions onEdit={() => onEdit(row)} onDelete={() => onDelete(row)} />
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

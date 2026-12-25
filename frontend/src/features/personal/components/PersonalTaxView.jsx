import { formatDate, money } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";

export default function PersonalTaxView({ rows, stats, tab, onTab, onAdd, onEdit, onDelete, onRenew, onExpense, onUndo, currency }) {
  const list = (rows || []).filter((row) => tab === "all" || row.tax.type === tab);
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Tax</h1><p>Log payments here. Push to expenses only when you want them counted</p></div>
        <button className="btn btn-primary" onClick={onAdd}>+ Add Tax Payment</button>
      </div>
      <div className="grid grid-3" style={{ marginBottom: 16 }}>
        <div className="card stat-card"><div className="label">Logged payments</div><div className="value">{money(stats?.loggedTotal, currency)}</div><div className="sub">{stats?.entryCount || 0} entries</div></div>
        <div className="card stat-card"><div className="label">Next due</div><div className="value" style={{ fontSize: 20 }}>{stats?.nextDue ? formatDate(stats.nextDue) : "—"}</div><div className="sub">{stats?.nextTitle || "No upcoming date"}</div></div>
        <div className="card stat-card"><div className="label">Last payment</div><div className="value" style={{ fontSize: 20 }}>{stats?.lastPaidOn ? formatDate(stats.lastPaidOn) : "—"}</div><div className="sub">{stats?.lastPaidOn ? money(stats.lastAmount, currency) : "None yet"}</div></div>
      </div>
      <div className="seg" role="tablist" style={{ marginBottom: 12 }}>
        {[["all", "All"], ["Water tax", "Water Tax"], ["Property tax", "Property Tax"], ["Advance tax", "Adv Tax"]].map(([id, label]) => (
          <button key={id} type="button" className={"seg-btn" + (tab === id ? " active" : "")} onClick={() => onTab(id)}>{label}</button>
        ))}
      </div>
      <div className="card">
        <EmptyTable empty={tab === "all" ? "No tax payments logged yet" : `No ${tab} payments logged yet`}>
          {list.length ? (
            <table>
              <thead><tr><th>Paid on</th><th>Type / property</th><th>Period</th><th>Amount</th><th>Next due</th><th></th></tr></thead>
              <tbody>
                {list.map((row) => {
                  const tax = row.tax;
                  const label = tax.title || (tax.type + (tax.account ? " · " + tax.account : ""));
                  return (
                    <tr key={tax.id}>
                      <td>{formatDate(tax.paidOn)}</td>
                      <td><strong>{label}</strong></td>
                      <td>{row.periodLabel || <span className="muted">—</span>}</td>
                      <td className="amount">{money(tax.amount, currency)}</td>
                      <td>{formatDate(tax.nextDue)}</td>
                      <PersonalActions
                        extra={
                          <>
                            <button className="btn btn-ghost btn-sm" disabled={!row.dueArrived} title={row.dueArrived ? "Carry forward type, property and amount to the next period" : `Available once this period's due date (${formatDate(tax.nextDue)}) arrives`} onClick={() => onRenew(tax)}>Log next</button>
                            {row.hasExpense
                              ? <button className="btn btn-ghost btn-sm" onClick={() => onUndo(row)}>Undo</button>
                              : <button className="btn btn-ok btn-sm" onClick={() => onExpense(row)}>Expense</button>}
                          </>
                        }
                        onEdit={() => onEdit(tax)}
                        onDelete={() => onDelete(tax)}
                      />
                    </tr>
                  );
                })}
              </tbody>
            </table>
          ) : null}
        </EmptyTable>
      </div>
    </section>
  );
}

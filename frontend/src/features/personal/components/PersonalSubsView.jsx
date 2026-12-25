import { formatDate, money } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";

export default function PersonalSubsView({ rows, filter, cat, onFilter, onCat, onAdd, onEdit, onDelete, onRenew, onExpense, onUndo, currency }) {
  let list = [...(rows || [])].filter((row) => (row.subscription.category || "Entertainment") === cat);
  if (filter === "active") list = list.filter((row) => row.current);
  if (filter === "history") list = list.filter((row) => row.subscription.status === "ended");
  if (filter === "paused") list = list.filter((row) => row.subscription.status === "paused");
  if (filter === "stopped") list = list.filter((row) => row.subscription.status === "stopped");
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Subscriptions</h1><p>Entertainment and education — last paid and next due</p></div>
        <button className="btn btn-primary" onClick={onAdd}>+ Add Subscription</button>
      </div>
      <div className="filters" style={{ alignItems: "center", justifyContent: "space-between" }}>
        <select value={filter} onChange={(e) => onFilter(e.target.value)}>
          <option value="active">Active</option>
          <option value="all">All</option>
          <option value="history">Past</option>
          <option value="paused">Paused</option>
          <option value="stopped">Stopped</option>
        </select>
        <div className="seg" role="tablist">
          <button type="button" className={"seg-btn" + (cat === "Entertainment" ? " active" : "")} onClick={() => onCat("Entertainment")}>Entertainment</button>
          <button type="button" className={"seg-btn" + (cat === "Education" ? " active" : "")} onClick={() => onCat("Education")}>Education</button>
        </div>
      </div>
      <div className="card">
        <EmptyTable empty={cat === "Education" ? "No education subscriptions yet" : "No subscriptions yet"}>
          {list.length ? (
            <table>
              <thead><tr><th>Service</th><th>Amount</th><th>Last paid</th><th>Next due</th><th>Status</th><th></th></tr></thead>
              <tbody>
                {list.map((row) => {
                  const sub = row.subscription;
                  return (
                    <tr key={sub.id} className={sub.status === "ended" ? "util-past" : ""}>
                      <td><strong>{sub.name}</strong></td>
                      <td className="amount">{money(sub.amount, currency)}</td>
                      <td>{formatDate(sub.lastPaid)}</td>
                      <td>{row.oneTime || sub.status === "stopped" || sub.status === "ended" ? "—" : formatDate(sub.nextDue)}</td>
                      <td><span className={"pill " + (row.status?.pill || "")}>{row.status?.label}</span></td>
                      <PersonalActions
                        extra={
                          <>
                            {sub.status === "paused" || row.oneTime || sub.status === "ended" ? null : <button className="btn btn-ok btn-sm" onClick={() => onRenew(sub)}>Renew</button>}
                            {row.hasExpense
                              ? <button className="btn btn-ghost btn-sm" onClick={() => onUndo(row)}>Undo</button>
                              : <button className="btn btn-ok btn-sm" onClick={() => onExpense(row)}>Expense</button>}
                          </>
                        }
                        onEdit={() => onEdit(sub)}
                        onDelete={() => onDelete(sub)}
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

import { formatDate, money, UTILITY_TYPES } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";

export default function PersonalUtilitiesView({ rows, stats, filter, onFilter, onAdd, onEdit, onDelete, onRenew, onExpense, onUndo, currency }) {
  let list = [...(rows || [])];
  if (filter === "current") list = list.filter((row) => row.current);
  if (filter === "history") list = list.filter((row) => row.utility.status === "ended");
  if (filter === "paused") list = list.filter((row) => row.utility.status === "paused");
  if (filter === "stopped") list = list.filter((row) => row.utility.status === "stopped");
  if (UTILITY_TYPES.includes(filter)) list = list.filter((row) => row.utility.type === filter);
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Utility bills</h1><p>Internet, mobile, EB — renew with dates, or stop</p></div>
        <button className="btn btn-primary" onClick={onAdd}>+ Add Bill</button>
      </div>
      <div className="filters">
        <select value={filter} onChange={(e) => onFilter(e.target.value)}>
          <option value="current">Current</option>
          <option value="all">All</option>
          <option value="history">Past</option>
          <option value="paused">Paused</option>
          <option value="stopped">Stopped</option>
          <option value="Internet">Internet</option>
          <option value="Mobile">Mobile</option>
          <option value="Electricity (EB)">Electricity (EB)</option>
        </select>
      </div>
      <div className="grid grid-3" style={{ marginBottom: 16 }}>
        <div className="card stat-card"><div className="label">Active bills</div><div className="value">{stats?.activeCount || 0}</div><div className="sub">{money(stats?.monthEstimate, currency)} / month est.</div></div>
        <div className="card stat-card"><div className="label">Next due</div><div className="value" style={{ fontSize: 20 }}>{stats?.nextDue ? formatDate(stats.nextDue) : "—"}</div><div className="sub">{stats?.nextName ? `${stats.nextName} · ${money(stats.nextAmount, currency)}` : "None scheduled"}</div></div>
        <div className="card stat-card"><div className="label">Due in 7 days</div><div className="value">{stats?.soonCount || 0}</div><div className="sub">including overdue</div></div>
      </div>
      <div className="card">
        <EmptyTable empty="No utility bills yet — add internet, mobile, or EB">
          {list.length ? (
            <table>
              <thead><tr><th>Bill</th><th>Amount</th><th>Start</th><th>Expires</th><th>Status</th><th></th></tr></thead>
              <tbody>
                {list.map((row) => {
                  const util = row.utility;
                  const paused = util.status === "paused";
                  const ended = util.status === "ended";
                  return (
                    <tr key={util.id} className={row.current ? "util-current" : "util-past"}>
                      <td><strong>{util.name}</strong></td>
                      <td className="amount">{money(util.amount, currency)}</td>
                      <td>{formatDate(row.startDate)}</td>
                      <td>{util.status === "stopped" ? "—" : formatDate(util.nextDue)}</td>
                      <td>
                        <span className={"pill " + (row.status?.pill || "")}>{row.status?.label}</span>
                        {row.alreadyRenewed ? <span className="pill pill-muted" style={{ marginLeft: 6 }}>Renewed ✓</span> : null}
                      </td>
                      <PersonalActions
                        extra={
                          <>
                            {paused || ended || util.role !== "current" || row.alreadyRenewed ? null : <button className="btn btn-ok btn-sm" onClick={() => onRenew(util)}>Renew</button>}
                            {row.hasExpense
                              ? <button className="btn btn-ghost btn-sm" onClick={() => onUndo(row)}>Undo</button>
                              : <button className="btn btn-ok btn-sm" onClick={() => onExpense(row)}>Expense</button>}
                          </>
                        }
                        onEdit={() => onEdit(util)}
                        onDelete={() => onDelete(util)}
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

import { formatDisplayDate } from "../leaveFormat";

export default function LeaveBalancesView({ list, onEdit }) {
  if (!list) return null;
  return (
    <section className="view view-active" aria-labelledby="balances-title">
      <div className="view-header">
        <div>
          <h1 id="balances-title">Leave Balances</h1>
          <p className="view-subtitle">Current balance by leave type. Edit opening values in Settings.</p>
        </div>
        <div className="view-header-meta">
          <span className="chip">Year {list.year}</span>
          <span className="chip chip-muted">As of {list.openingAsOf || "—"}</span>
          <button type="button" className="btn btn-secondary btn-sm" onClick={onEdit}>Edit in Settings</button>
        </div>
      </div>
      <div className="table-wrap">
        <table className="data-table balances-table">
          <thead>
            <tr>
              <th>Leave Name</th>
              <th>Current Balance</th>
              <th>Expiry Date</th>
            </tr>
          </thead>
          <tbody>
            {list.rows.map((row) => (
              <tr key={row.name} className={row.total ? "balance-total-row" : ""}>
                <td>
                  <strong>{row.name}</strong>
                  <div className="meta">{row.detail}</div>
                </td>
                <td>{row.balance}</td>
                <td>{row.expiry && row.expiry !== "No expiry" ? formatDisplayDate(row.expiry) : row.expiry}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <p className="card-hint balances-list-hint">{list.hint}</p>
    </section>
  );
}

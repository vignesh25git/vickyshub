export default function LeaveActualView({ board, type, search, onType, onSearch, onNew, onEdit, onDelete }) {
  if (!board) return null;
  return (
    <section className="view view-active" aria-labelledby="actual-title">
      <div className="view-header">
        <div>
          <h1 id="actual-title">Actual Leaves</h1>
          <p className="view-subtitle">Record leaves taken — balances update automatically</p>
        </div>
        <button type="button" className="btn btn-primary" onClick={onNew}>+ Apply Leave</button>
      </div>
      <div className="toolbar">
        <label className="search-field">
          <span className="sr-only">Search actual leaves</span>
          <input type="search" placeholder="Search by reason or type…" value={search} onChange={(e) => onSearch(e.target.value)} />
        </label>
        <div className="filter-btns" role="group" aria-label="Filter by leave type">
          {["all", "CL", "EL", "SL"].map((value) => (
            <button key={value} type="button" className={"btn btn-sm filter-btn" + (type === value ? " active" : "")} onClick={() => onType(value)}>
              {value === "all" ? "All" : value}
            </button>
          ))}
        </div>
      </div>
      <div className="table-wrap">
        <table className="data-table">
          <thead>
            <tr>
              <th>Date</th><th>Type</th><th>Half Day</th><th>Days</th><th>Reason</th><th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {!board.rows.length ? (
              <tr className="empty-row"><td colSpan="6">No actual leaves match this filter.</td></tr>
            ) : board.rows.map((row) => (
              <tr key={row.leave.id}>
                <td>{row.leave.date}</td>
                <td>{row.leave.type}</td>
                <td>{row.leave.halfDay ? "Yes" : "No"}</td>
                <td>{row.days}</td>
                <td>{row.leave.reason || ""}</td>
                <td className="actions">
                  <button type="button" className="btn btn-sm btn-secondary" onClick={() => onEdit(row.leave)}>Edit</button>
                  <button type="button" className="btn btn-sm btn-danger" onClick={() => onDelete(row.leave.id)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="table-totals" aria-live="polite">
        <span>Entries: <strong>{board.count}</strong></span>
        <span>Days: <strong>{board.days}</strong></span>
        <span>CL: <strong>{board.CL}</strong></span>
        <span>EL: <strong>{board.EL}</strong></span>
        <span>SL: <strong>{board.SL}</strong></span>
      </div>
    </section>
  );
}

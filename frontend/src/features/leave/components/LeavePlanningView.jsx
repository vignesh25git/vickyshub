export default function LeavePlanningView({
  board,
  status,
  type,
  search,
  onStatus,
  onType,
  onSearch,
  onNew,
  onEdit,
  onDelete,
  onTaken,
  onNotTaken,
}) {
  if (!board) return null;
  const snap = board.snapshot;
  return (
    <section className="view view-active" aria-labelledby="plan-title">
      <div className="view-header">
        <div>
          <h1 id="plan-title">Leave Planning</h1>
          <p className="view-subtitle">Create and manage planned leaves</p>
        </div>
        <div className="view-header-meta plan-live-meta">
          <span className="chip">Planned EL: {snap.plannedEL}</span>
          <span className="chip">Carry left: {snap.elCarryAfterPlans}</span>
          <span className="chip chip-muted">Current year left: {snap.currentYearEL}</span>
          <button type="button" className="btn btn-primary" onClick={onNew}>+ Plan Leave</button>
        </div>
      </div>
      <div className="toolbar">
        <label className="search-field">
          <span className="sr-only">Search planned leaves</span>
          <input type="search" placeholder="Search by reason or type…" value={search} onChange={(e) => onSearch(e.target.value)} />
        </label>
        <div className="filter-btns" role="group" aria-label="Filter by status">
          {["all", "Planned", "Approved", "Taken", "Not Taken", "Cancelled"].map((value) => (
            <button key={value} type="button" className={"btn btn-sm filter-btn" + (status === value ? " active" : "")} onClick={() => onStatus(value)}>
              {value === "all" ? "All" : value}
            </button>
          ))}
        </div>
        <div className="filter-btns" role="group" aria-label="Filter by leave type">
          {["all", "CL", "EL", "SL"].map((value) => (
            <button key={value} type="button" className={"btn btn-sm filter-btn" + (type === value ? " active" : "")} onClick={() => onType(value)}>
              {value === "all" ? "All" : value}
            </button>
          ))}
        </div>
      </div>
      <div className="table-wrap table-wrap-fit">
        <table className="data-table data-table-fit">
          <thead>
            <tr>
              <th>Start</th><th>End</th><th>Type</th><th>Days</th><th>Working</th>
              <th>Holiday</th><th>Weekend</th><th>Balance</th><th>Status</th><th>Action</th>
            </tr>
          </thead>
          <tbody>
            {!board.rows.length ? (
              <tr className="empty-row"><td colSpan="10">No planned leaves yet.</td></tr>
            ) : board.rows.map((row) => (
              <tr key={row.plan.id}>
                <td>{row.plan.startDate}</td>
                <td>{row.plan.endDate}</td>
                <td>{row.plan.type}</td>
                <td>{row.total}</td>
                <td>{row.working}</td>
                <td>{row.holidayOverlap}</td>
                <td>{row.weekendOverlap}</td>
                <td>{row.balance}</td>
                <td>{row.plan.status || "Planned"}</td>
                <td className="actions action-cell">
                  {row.canUntake ? (
                    <button type="button" className="btn btn-sm btn-secondary" onClick={() => onNotTaken(row.plan.id)}>Not Taken</button>
                  ) : row.canTake ? (
                    <button type="button" className="btn btn-sm btn-primary" onClick={() => onTaken(row.plan.id)}>Taken</button>
                  ) : null}
                  <button type="button" className="btn btn-sm btn-icon-action" title="Edit" aria-label="Edit" onClick={() => onEdit(row.plan)}>Edit</button>
                  <button type="button" className="btn btn-sm btn-icon-action btn-icon-danger" title="Delete" aria-label="Delete" onClick={() => onDelete(row.plan.id)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="table-totals" aria-live="polite">
        <span>Plans: <strong>{board.count}</strong></span>
        <span>Working days: <strong>{board.working}</strong></span>
        <span>CL: <strong>{board.CL}</strong></span>
        <span>EL: <strong>{board.EL}</strong></span>
        <span>SL: <strong>{board.SL}</strong></span>
      </div>
    </section>
  );
}

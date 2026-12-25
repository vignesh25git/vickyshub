export default function LeaveHolidaysView({ holidays, search, type, onSearch, onType, onImport, onNew, onEdit, onDelete }) {
  const rows = (holidays || [])
    .filter((holiday) => type === "all" || holiday.type === type)
    .filter((holiday) => {
      const query = search.trim().toLowerCase();
      if (!query) return true;
      return `${holiday.name} ${holiday.type} ${holiday.date}`.toLowerCase().includes(query);
    })
    .slice()
    .sort((a, b) => a.date.localeCompare(b.date));
  return (
    <section className="view view-active" aria-labelledby="holidays-title">
      <div className="view-header">
        <div>
          <h1 id="holidays-title">Holiday Management</h1>
          <p className="view-subtitle">Maintain yearly public holidays and optional days off</p>
        </div>
        <div className="view-header-actions">
          <button type="button" className="btn btn-secondary" onClick={onImport}>Import</button>
          <button type="button" className="btn btn-primary" onClick={onNew}>+ Add Holiday</button>
        </div>
      </div>
      <div className="toolbar">
        <label className="search-field">
          <span className="sr-only">Search holidays</span>
          <input type="search" placeholder="Search holidays…" value={search} onChange={(e) => onSearch(e.target.value)} />
        </label>
        <select aria-label="Filter by holiday type" value={type} onChange={(e) => onType(e.target.value)}>
          <option value="all">All types</option>
          <option value="National Holiday">National Holiday</option>
          <option value="Festival">Festival</option>
          <option value="Optional Holiday">Optional Holiday</option>
          <option value="Weekend">Weekend</option>
        </select>
      </div>
      <div className="table-wrap">
        <table className="data-table">
          <thead>
            <tr><th>Date</th><th>Name</th><th>Type</th><th>Actions</th></tr>
          </thead>
          <tbody>
            {!rows.length ? (
              <tr className="empty-row"><td colSpan="4">No holidays added.</td></tr>
            ) : rows.map((holiday) => (
              <tr key={holiday.id}>
                <td>{holiday.date}</td>
                <td>{holiday.name}</td>
                <td>{holiday.type}</td>
                <td className="actions">
                  <button type="button" className="btn btn-sm btn-secondary" onClick={() => onEdit(holiday)}>Edit</button>
                  <button type="button" className="btn btn-sm btn-danger" onClick={() => onDelete(holiday.id)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}

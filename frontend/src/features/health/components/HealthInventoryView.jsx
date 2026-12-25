import { useMemo, useState } from "react";
import { formatDate } from "../healthFormat";

export default function HealthInventoryView({
  inventory,
  planner,
  view,
  onView,
  planStart,
  planDays,
  onPlanStart,
  onPlanDays,
  onAdd,
  onEdit,
  onDelete,
  onAdjust,
}) {
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("all");
  const list = useMemo(() => {
    const q = search.toLowerCase();
    return (inventory || []).filter((item) => !q || (item.med || "").toLowerCase().includes(q)).filter((item) => {
      if (statusFilter === "active") return item.active;
      if (statusFilter === "inactive") return !item.active;
      return true;
    });
  }, [inventory, search, statusFilter]);
  return (
    <div className="tab-panel active">
      <div className="inv-tabs">
        <button type="button" className={"inv-tab" + (view === "stock" ? " active" : "")} onClick={() => onView("stock")}><i className="bi bi-box-seam"></i> Current Stock</button>
        <button type="button" className={"inv-tab" + (view === "planner" ? " active" : "")} onClick={() => onView("planner")}><i className="bi bi-calendar2-month"></i> Monthly Planner</button>
      </div>
      {view === "stock" ? (
        <>
          <div className="toolbar mb-3">
            <div className="search-wrap"><i className="bi bi-search"></i><input type="text" className="search-input" placeholder="Search inventory..." value={search} onChange={(e) => setSearch(e.target.value)} /></div>
            <div className="toolbar-right">
              <select className="form-select form-select-sm" value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)} style={{ width: "auto" }}>
                <option value="all">All Tablets</option>
                <option value="active">Active Tablets</option>
                <option value="inactive">Inactive Tablets</option>
              </select>
              <button className="btn-primary-custom" onClick={onAdd}><i className="bi bi-plus-lg"></i> Add Stock</button>
            </div>
          </div>
          <div className="table-responsive">
            <table className="table-custom">
              <thead><tr><th>Medicine</th><th>Current Qty</th><th>Min Qty</th><th>Expiry Date</th><th>Purchase Date</th><th>Last Updated</th><th>Runs Out On</th><th>Status</th><th>Actions</th></tr></thead>
              <tbody>
                {!list.length ? <tr><td colSpan="9"><div className="no-results">{search ? "No matches." : "No inventory records yet."}</div></td></tr> : list.map((item) => (
                  <tr key={item.id}>
                    <td><strong>{item.med}</strong></td>
                    <td className={"stock-" + item.status}>{item.qty}</td>
                    <td>{item.minQty}</td>
                    <td>{formatDate(item.expiry)}</td>
                    <td>{formatDate(item.purchase)}</td>
                    <td>{item.lastUpdated ? new Date(item.lastUpdated).toLocaleDateString("en-IN") : "—"}</td>
                    <td>{item.runOutDate === "out" ? "Out of stock" : item.runOutDate ? formatDate(item.runOutDate) : "—"}</td>
                    <td><span className={"stock-chip " + item.status}>{item.status === "ok" ? "Sufficient" : item.status === "low" ? "Low Stock" : "Out of Stock"}</span></td>
                    <td>
                      <div className="d-flex gap-1">
                        <button className="btn-icon success" onClick={() => onAdjust(item, 1)} title="Add"><i className="bi bi-plus-lg"></i></button>
                        <button className="btn-icon" onClick={() => onAdjust(item, -1)} title="Reduce"><i className="bi bi-dash"></i></button>
                        <button className="btn-icon" onClick={() => onEdit(item)} title="Edit"><i className="bi bi-pencil"></i></button>
                        <button className="btn-icon danger" onClick={() => onDelete(item.id)} title="Delete"><i className="bi bi-trash"></i></button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      ) : (
        <>
          <div className="planner-bar">
            <div>
              <label className="form-label">Start date</label>
              <input type="date" className="form-control form-control-sm" value={planStart} onChange={(e) => onPlanStart(e.target.value)} />
            </div>
            <div>
              <label className="form-label">Duration</label>
              <select className="form-select form-select-sm" value={planDays} onChange={(e) => onPlanDays(Number(e.target.value))}>
                <option value="7">7 days</option>
                <option value="14">14 days</option>
                <option value="30">30 days (1 month)</option>
                <option value="60">60 days</option>
                <option value="90">90 days</option>
              </select>
            </div>
            <div className="planner-hint">{planner ? planner.hint : "Pick a start date to see how much stock you need."}</div>
          </div>
          <div className="table-responsive">
            <table className="table-custom">
              <thead><tr><th>Medicine</th><th>Unit</th><th>Per day</th><th>Days due</th><th>Needed</th><th>At start</th><th>To buy</th></tr></thead>
              <tbody>
                {!planner || !planner.rows.length ? <tr><td colSpan="7"><div className="no-results">No active medicines with doses set.</div></td></tr> : planner.rows.map((row) => row.occasional ? (
                  <tr key={row.name}>
                    <td><strong>{row.name}</strong>{row.strength ? <span className="text-muted fs-12"> {row.strength}</span> : null}<div className="fs-12 text-muted">As needed</div></td>
                    <td>{row.unit}</td>
                    <td colSpan="3" className="text-muted">Varies — stock as you prefer</td>
                    <td>{row.inStockNow}</td>
                    <td className="text-muted">—</td>
                  </tr>
                ) : (
                  <tr key={row.name}>
                    <td><strong>{row.name}</strong>{row.strength ? <span className="text-muted fs-12"> {row.strength}</span> : null}{row.frequency === "alternate" ? <span className="fs-12 text-muted"> (alt days)</span> : null}</td>
                    <td>{row.unit}</td>
                    <td>{row.dailyDose}</td>
                    <td>{row.daysDue}</td>
                    <td><strong>{row.needed}</strong></td>
                    <td>{row.atStart}</td>
                    <td className={Number(row.toBuy) > 0 ? "buy-need" : "buy-ok"}>{Number(row.toBuy) > 0 ? row.toBuy : "✓ Enough"}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <p className="text-muted fs-12 mt-2 mb-0"><i className="bi bi-info-circle"></i> Based on active medicines and their morning / afternoon / night doses. Occasional (as-needed) medicines are listed separately and not auto-totalled.</p>
        </>
      )}
    </div>
  );
}

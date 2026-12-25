import { formatDate } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";

export default function PersonalDocumentsView({ rows, filter, onFilter, onAdd, onEdit, onDelete, onExpense, onUndo }) {
  let list = [...(rows || [])];
  if (filter === "soon") list = list.filter((row) => row.status?.days != null && row.status.days >= 0 && row.status.days <= 60);
  if (filter === "expired") list = list.filter((row) => row.status?.days != null && row.status.days < 0);
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Insurance &amp; Docs</h1><p>Bike/car insurance, driving licence, RC — never miss a renewal</p></div>
        <button className="btn btn-primary" onClick={onAdd}>+ Add</button>
      </div>
      <div className="filters" style={{ alignItems: "center", justifyContent: "space-between" }}>
        <select value={filter} onChange={(e) => onFilter(e.target.value)}>
          <option value="all">All</option>
          <option value="soon">Expiring soon</option>
          <option value="expired">Expired</option>
        </select>
      </div>
      <div className="card">
        <EmptyTable empty="No insurance or documents added yet">
          {list.length ? (
            <table>
              <thead><tr><th>Document</th><th>Number</th><th>Expiry</th><th>Status</th><th></th></tr></thead>
              <tbody>
                {list.map((row) => (
                  <tr key={row.document.id}>
                    <td><strong>{row.document.name || row.document.type}</strong><div className="muted">{row.document.type}{row.document.provider ? " · " + row.document.provider : ""}</div></td>
                    <td>{row.document.number || "—"}</td>
                    <td>{formatDate(row.document.expiryDate)}</td>
                    <td><span className={"pill " + (row.status?.pill || "")}>{row.status?.label}</span></td>
                    <PersonalActions
                      extra={row.hasExpense ? <button className="btn btn-ghost btn-sm" onClick={() => onUndo(row)}>Undo</button> : <button className="btn btn-ok btn-sm" onClick={() => onExpense(row)}>Expense</button>}
                      onEdit={() => onEdit(row.document)}
                      onDelete={() => onDelete(row.document)}
                    />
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

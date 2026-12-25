import { formatDate, money } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";

export default function PersonalDuesView({ rows, filter, onFilter, onAdd, onEdit, onDelete, onSettle, currency }) {
  let list = [...(rows || [])];
  if (filter === "open") list = list.filter((row) => row.due.status !== "paid");
  if (filter === "paid") list = list.filter((row) => row.due.status === "paid");
  if (filter === "i_owe") list = list.filter((row) => row.due.direction !== "owed_to_me" && row.due.status !== "paid");
  if (filter === "owed_to_me") list = list.filter((row) => row.due.direction === "owed_to_me" && row.due.status !== "paid");
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Dues</h1><p>Money you owe and money owed to you</p></div>
        <button className="btn btn-primary" onClick={onAdd}>+ Add Due</button>
      </div>
      <div className="filters">
        <select value={filter} onChange={(e) => onFilter(e.target.value)}>
          <option value="open">Open</option>
          <option value="all">All</option>
          <option value="i_owe">I owe</option>
          <option value="owed_to_me">Owed to me</option>
          <option value="paid">Settled</option>
        </select>
      </div>
      <div className="card">
        <EmptyTable empty="No dues yet — add one to start tracking">
          {list.length ? (
            <table>
              <thead><tr><th>Title</th><th>Who</th><th>Amount</th><th>Due</th><th>Status</th><th></th></tr></thead>
              <tbody>
                {list.map((row) => (
                  <tr key={row.due.id}>
                    <td><strong>{row.due.title}</strong></td>
                    <td>{row.due.person || "—"}</td>
                    <td className={"amount " + (row.due.direction === "owed_to_me" ? "amount-in" : "amount-out")}>{money(row.due.amount, currency)}</td>
                    <td>{formatDate(row.due.dueDate)}</td>
                    <td><span className={"pill " + row.statusPill}>{row.statusLabel}</span></td>
                    <PersonalActions
                      extra={row.due.status !== "paid" ? <button className="btn btn-ok btn-sm" onClick={() => onSettle(row.due)}>Mark paid</button> : null}
                      onEdit={() => onEdit(row.due)}
                      onDelete={() => onDelete(row.due)}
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

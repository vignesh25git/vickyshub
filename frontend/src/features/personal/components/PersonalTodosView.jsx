import { formatDate, money } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";

export default function PersonalTodosView({ todos, today, kind, filter, onKind, onFilter, onAdd, onEdit, onDelete, onToggle, currency }) {
  const isToday = kind === "today";
  let list = [...(todos || [])].filter((row) => (row.kind || "todo") === kind);
  if (filter === "open") list = list.filter((row) => !row.done);
  if (filter === "done") list = list.filter((row) => row.done);
  list.sort((a, b) => (a.dueDate || "9999").localeCompare(b.dueDate || "9999"));
  const isBuy = kind === "buy";
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Todo</h1><p>Tasks and things you plan to buy</p></div>
        {!isToday ? <button className="btn btn-primary" onClick={onAdd}>+ Add</button> : null}
      </div>
      <div className="filters" style={{ alignItems: "center", justifyContent: "space-between" }}>
        {!isToday ? (
          <select value={filter} onChange={(e) => onFilter(e.target.value)}>
            <option value="open">Open</option>
            <option value="all">All</option>
            <option value="done">Done</option>
          </select>
        ) : <span />}
        <div className="seg" role="tablist">
          <button type="button" className={"seg-btn" + (kind === "todo" ? " active" : "")} onClick={() => onKind("todo")}>Todo</button>
          <button type="button" className={"seg-btn" + (kind === "buy" ? " active" : "")} onClick={() => onKind("buy")}>Buy list</button>
          <button type="button" className={"seg-btn" + (kind === "today" ? " active" : "")} onClick={() => onKind("today")}>Today</button>
        </div>
      </div>
      <div className="card">
        {isToday ? (
          <EmptyTable empty="Nothing due today — dues, reminders and payments will show up here on their due date">
            {(today?.overdue || []).length || (today?.dueToday || []).length ? (
              <>
                {(today.overdue || []).length ? <div className="section-title" style={{ margin: "0 0 8px" }}>Overdue ({today.overdue.length})</div> : null}
                {(today.overdue || []).map((event) => (
                  <div className="upcoming-item" key={"o" + event.kind + event.title}><div className="when overdue">{event.kind}</div><div><strong>{event.title}</strong><span>{event.sub}</span></div></div>
                ))}
                {(today.dueToday || []).length ? <div className="section-title" style={{ margin: "18px 0 8px" }}>Due today ({today.dueToday.length})</div> : null}
                {(today.dueToday || []).map((event) => (
                  <div className="upcoming-item" key={"t" + event.kind + event.title}><div className="when soon">{event.kind}</div><div><strong>{event.title}</strong><span>{event.sub}</span></div></div>
                ))}
              </>
            ) : null}
          </EmptyTable>
        ) : (
          <EmptyTable empty={isBuy ? "Nothing on the buy list yet" : "No todos yet"}>
            {list.length ? (
              <table>
                <thead><tr><th></th><th>{isBuy ? "Item" : "Todo"}</th>{isBuy ? <th>Est. amount</th> : null}<th>When</th><th></th></tr></thead>
                <tbody>
                  {list.map((row) => (
                    <tr key={row.id} className={row.done ? "muted" : ""}>
                      <td><input type="checkbox" checked={!!row.done} onChange={() => onToggle(row)} /></td>
                      <td><strong>{row.title}</strong></td>
                      {isBuy ? <td className="amount">{row.amount ? money(row.amount, currency) : "—"}</td> : null}
                      <td>{formatDate(row.dueDate)}</td>
                      <PersonalActions onEdit={() => onEdit(row)} onDelete={() => onDelete(row)} />
                    </tr>
                  ))}
                </tbody>
              </table>
            ) : null}
          </EmptyTable>
        )}
      </div>
    </section>
  );
}

import { formatDate } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";

export default function PersonalRemindersView({ rows, filter, onFilter, onAdd, onEdit, onDelete, onToggle }) {
  let list = [...(rows || [])];
  if (filter === "open") list = list.filter((row) => !row.reminder.done);
  if (filter === "done") list = list.filter((row) => row.reminder.done);
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Reminders</h1><p>Anything you don’t want to miss</p></div>
        <button className="btn btn-primary" onClick={onAdd}>+ Add Reminder</button>
      </div>
      <div className="filters">
        <select value={filter} onChange={(e) => onFilter(e.target.value)}>
          <option value="open">Open</option>
          <option value="all">All</option>
          <option value="done">Done</option>
        </select>
      </div>
      <div className="card">
        <EmptyTable empty="No reminders yet">
          {list.length ? (
            <table>
              <thead><tr><th></th><th>Reminder</th><th>When</th><th></th></tr></thead>
              <tbody>
                {list.map((row) => (
                  <tr key={row.reminder.id}>
                    <td><input type="checkbox" checked={!!row.reminder.done} onChange={() => onToggle(row.reminder)} /></td>
                    <td className={row.reminder.done ? "muted" : ""}><strong>{row.reminder.title}</strong></td>
                    <td>{formatDate(row.reminder.dueDate)}</td>
                    <PersonalActions onEdit={() => onEdit(row.reminder)} onDelete={() => onDelete(row.reminder)} />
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

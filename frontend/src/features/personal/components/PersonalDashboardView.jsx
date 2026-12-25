import { formatDate, money } from "../personalFormat";

export default function PersonalDashboardView({
  board,
  upcomingDays,
  onUpcomingDays,
  onToggleReminder,
  onMarkCardPaid,
  onMarkCardNoDue,
  onReviewStatement,
  currency,
}) {
  if (!board) return null;
  const dash = board.dashboard || {};
  return (
    <section className="view active">
      <div className="page-header"><div><h1>Dashboard</h1><p>What’s due, spent, and coming up</p></div></div>
      <div className="grid grid-4">
        <div className={"card stat-card" + (dash.overdueCount ? " alert" : "")}>
          <div className="label">Overdue</div>
          <div className="value">{dash.overdueCount || 0}</div>
          <div className="sub">{dash.soonCount || 0} due in 7 days</div>
        </div>
        <div className="card stat-card">
          <div className="label">You owe</div>
          <div className="value">{money(dash.iOwe, currency)}</div>
          <div className="sub">{money(dash.owedMe, currency)} owed to you</div>
        </div>
        <div className="card stat-card">
          <div className="label">This month spent</div>
          <div className="value">{money(dash.monthSpend, currency)}</div>
          <div className="sub">{dash.monthExpenseCount || 0} expenses</div>
        </div>
        <div className="card stat-card">
          <div className="label">Subs / month</div>
          <div className="value">{money(dash.subMonthly, currency)}</div>
          <div className="sub">{dash.activeSubCount || 0} active</div>
        </div>
      </div>
      <h2 className="section-title">Attention</h2>
      {(board.attention || []).length ? board.attention.map((event) => (
        <div className={"alert-card" + (event.days < 0 ? "" : " warn")} key={event.kind + event.title + event.date}>
          <div>
            <strong>{event.title}</strong>
            <span>{event.kind} · {event.due?.text} · {event.sub}</span>
          </div>
        </div>
      )) : <div className="card empty">Nothing urgent right now</div>}
      {(board.rentalAlerts || []).length ? (
        <div className="card" style={{ marginTop: 8 }}>
          <h2 className="section-title" style={{ margin: "0 0 8px" }}>Rental agreements</h2>
          {board.rentalAlerts.map((row) => (
            <div className={"alert-card" + (row.days < 0 ? "" : " warn")} key={row.title}>
              <div>
                <strong>{row.title}{row.tenant ? " · " + row.tenant : ""}</strong>
                <span>Agreement {row.days < 0 ? `expired on ${formatDate(row.agreementEnd)}` : `ends in ${row.days}d · ${formatDate(row.agreementEnd)}`}{row.dueDayLabel ? ` · ${row.timingLabel} · due on the ${row.dueDayLabel}` : ""}</span>
              </div>
            </div>
          ))}
        </div>
      ) : null}
      {(board.statementAlerts || []).length ? (
        <div className="card" style={{ marginTop: 8 }}>
          <h2 className="section-title" style={{ margin: "0 0 8px" }}>Statement review</h2>
          {board.statementAlerts.map((row) => (
            <div className="alert-card warn" key={row.cardId}>
              <div style={{ flex: 1 }}>
                <strong>{row.name}</strong>
                <span>Statement generated on {formatDate(row.statementDate)} ({row.sinceStatement}d ago) · review needed · due {formatDate(row.dueDate)}</span>
              </div>
              <button className="btn btn-ghost btn-sm" onClick={() => onReviewStatement(row)}>Reviewed</button>
            </div>
          ))}
        </div>
      ) : null}
      {(board.cardAlerts || []).length ? (
        <div className="card" style={{ marginTop: 8 }}>
          <h2 className="section-title" style={{ margin: "0 0 8px" }}>Credit card dues</h2>
          {board.cardAlerts.map((row) => (
            <div className={"alert-card" + (row.days < 0 ? "" : " warn")} key={row.cardId}>
              <div style={{ flex: 1 }}>
                <strong>{row.name}</strong>
                <span>Due {row.days < 0 ? `${Math.abs(row.days)}d overdue` : row.days === 0 ? "today" : `in ${row.days}d`} · {formatDate(row.dueDate)} · statement {formatDate(row.statementDate)}</span>
              </div>
              <button className="btn btn-ok btn-sm" onClick={() => onMarkCardPaid(row.cardId)}>Mark paid</button>
              <button className="btn btn-ghost btn-sm" onClick={() => onMarkCardNoDue(row.cardId)}>No dues</button>
            </div>
          ))}
        </div>
      ) : null}
      <div className="grid grid-2" style={{ marginTop: 8 }}>
        <div className="card">
          <div className="dash-upcoming-head">
            <h2 className="section-title">Upcoming</h2>
            <div className="seg" role="tablist">
              <button type="button" className={"seg-btn" + (upcomingDays === 7 ? " active" : "")} onClick={() => onUpcomingDays(7)}>7 days</button>
              <button type="button" className={"seg-btn" + (upcomingDays === 30 ? " active" : "")} onClick={() => onUpcomingDays(30)}>30 days</button>
            </div>
          </div>
          {(board.upcoming || []).length ? board.upcoming.map((event) => (
            <div className="upcoming-item" key={event.kind + event.title + event.date}>
              <div className={"when " + (event.due?.cls || "")}>{event.due?.text}</div>
              <div><strong>{event.title}</strong><span>{event.sub}</span></div>
            </div>
          )) : <div className="empty">No upcoming items in the next {upcomingDays} days</div>}
        </div>
        <div className="card">
          <h2 className="section-title" style={{ marginTop: 0 }}>Open reminders</h2>
          {(board.openReminders || []).length ? board.openReminders.map((row) => (
            <div className="remind-check" key={row.id}>
              <input type="checkbox" onChange={() => onToggleReminder(row)} />
              <div>
                <label>{row.title}</label>
                <div className="muted">{row.dueDate ? formatDate(row.dueDate) : "No date"}{row.notes ? " · " + row.notes : ""}</div>
              </div>
            </div>
          )) : <div className="empty">No open reminders</div>}
        </div>
      </div>
    </section>
  );
}

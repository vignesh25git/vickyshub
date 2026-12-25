import { formatDisplayDate, formatShortDate } from "../leaveFormat";

export default function LeaveDashboardView({ overview, settings }) {
  if (!overview) return null;
  const balances = overview.balances;
  const taken = overview.taken;
  const planning = overview.planning;
  return (
    <section className="view view-active" aria-labelledby="dash-title">
      <div className="view-header">
        <div>
          <h1 id="dash-title">Dashboard</h1>
          <p className="view-subtitle">Leave balances, upcoming plans, holidays, and suggestions</p>
        </div>
        <div className="view-header-meta">
          <span className="chip">Year {settings?.year ?? "—"}</span>
          <span className="chip chip-muted">Today: {overview.todayStatus}</span>
          <span className="chip chip-muted">As of {balances.openingAsOf || "—"}</span>
        </div>
      </div>
      <div className="card-grid balance-grid">
        <article className="card balance-card" data-type="cl">
          <header className="card-header"><h2>Casual Leave</h2><span className="badge badge-cl">CL</span></header>
          <div className="stat-row">
            <div className="stat"><span className="stat-label">Starting</span><span className="stat-value">{balances.CL.total}</span></div>
            <div className="stat"><span className="stat-label">Used since</span><span className="stat-value">{balances.CL.used}</span></div>
            <div className="stat accent"><span className="stat-label">Available</span><span className="stat-value">{balances.CL.available}</span></div>
          </div>
        </article>
        <article className="card balance-card" data-type="el">
          <header className="card-header"><h2>Earned Leave</h2><span className="badge badge-el">EL</span></header>
          <div className="stat-row">
            <div className="stat"><span className="stat-label">Carry fwd</span><span className="stat-value">{balances.EL.carryRemaining}</span></div>
            <div className="stat"><span className="stat-label">{settings?.year} year</span><span className="stat-value">{balances.EL.currentYearEarned}</span></div>
            <div className="stat"><span className="stat-label">Used EL</span><span className="stat-value">{balances.EL.used}</span></div>
            <div className="stat accent"><span className="stat-label">Available</span><span className="stat-value">{balances.EL.available}</span></div>
          </div>
        </article>
        <article className="card balance-card" data-type="sl">
          <header className="card-header"><h2>Sick Leave</h2><span className="badge badge-sl">SL</span></header>
          <div className="stat-row">
            <div className="stat"><span className="stat-label">Max</span><span className="stat-value">{balances.SL.max}</span></div>
            <div className="stat"><span className="stat-label">Taken</span><span className="stat-value">{balances.SL.takenYtd}</span></div>
            <div className="stat accent"><span className="stat-label">Left</span><span className="stat-value">{balances.SL.available}</span></div>
          </div>
        </article>
        <article className="card balance-card balance-total" data-type="total">
          <header className="card-header"><h2>Total Leave Taken</h2><span className="badge badge-total">Σ</span></header>
          <div className="stat-row taken-grid">
            <div className="stat"><span className="stat-label">CL</span><span className="stat-value">{taken.CL}</span></div>
            <div className="stat"><span className="stat-label">EL</span><span className="stat-value">{taken.EL}</span></div>
            <div className="stat"><span className="stat-label">SL</span><span className="stat-value">{taken.SL}</span></div>
            <div className="stat accent"><span className="stat-label">Total</span><span className="stat-value">{taken.total}</span></div>
          </div>
        </article>
      </div>
      <article className="card planning-snapshot" aria-label="Planning snapshot">
        <header className="card-header"><h2>Planning from this month</h2><span className="badge badge-el">Live</span></header>
        <div className="planning-snapshot-grid planning-snapshot-grid-3">
          <div className="stat accent"><span className="stat-label">Planned EL</span><span className="stat-value">{planning.plannedEL}</span></div>
          <div className="stat accent"><span className="stat-label">Remaining EL (carry fwd)</span><span className="stat-value">{planning.elCarryAfterPlans}</span></div>
          <div className="stat"><span className="stat-label">Remaining EL (current year)</span><span className="stat-value">{planning.currentYearEL}</span></div>
        </div>
      </article>
      <div className="card-grid widgets-grid">
        <WeekCard title="This Week" week={overview.thisWeek} empty="Nothing planned this week." />
        <WeekCard title="Next Week" week={overview.nextWeek} empty="Nothing planned next week." />
        <article className="card widget">
          <header className="card-header"><h2>This Month Summary</h2></header>
          <div className="widget-body">
            {overview.month.empty ? (
              <p className="empty-hint">No leave activity in {overview.month.monthName}.</p>
            ) : (
              <>
                <p><strong>{overview.month.monthName}</strong></p>
                <ul className="list-compact">
                  <li><span>Actual leave used</span><span className="meta">{overview.month.used} day(s)</span></li>
                  <li><span>CL / EL / SL</span><span className="meta">{overview.month.CL} / {overview.month.EL} / {overview.month.SL}</span></li>
                  <li><span>Planned starting this month</span><span className="meta">{overview.month.plannedStarting}</span></li>
                  <li><span>Holidays</span><span className="meta">{overview.month.holidays}</span></li>
                </ul>
              </>
            )}
          </div>
        </article>
      </div>
      <div className="card-grid widgets-grid widgets-grid-row2">
        <article className="card widget">
          <header className="card-header"><h2>Next Holiday Countdown</h2></header>
          <div className="widget-body countdown">
            {!overview.countdown.holiday ? (
              <p className="empty-hint">No holidays scheduled.</p>
            ) : (
              <>
                <div className="countdown-value">{overview.countdown.daysUntil === 0 ? "Today" : overview.countdown.daysUntil}</div>
                <p className="countdown-label">
                  {overview.countdown.daysUntil === 0 ? "" : "day(s) until "}
                  <strong>{overview.countdown.holiday.name}</strong> · {formatDisplayDate(overview.countdown.holiday.date)}
                </p>
              </>
            )}
          </div>
        </article>
        <article className="card widget">
          <header className="card-header"><h2>Upcoming Planned Leaves</h2></header>
          <ul className="list-compact">
            {!overview.upcomingPlanned.length ? <li className="empty-hint">No upcoming planned leaves.</li> : overview.upcomingPlanned.map((item) => (
              <li key={item.plan.id}>
                <span>
                  <strong>{item.plan.type}</strong> · {formatShortDate(item.plan.startDate)}
                  {item.plan.startDate !== item.plan.endDate ? ` – ${formatShortDate(item.plan.endDate)}` : ""}
                  <br /><span className="meta">{item.plan.reason || item.plan.status} · {item.working} working day(s)</span>
                </span>
                <span className="meta">{item.plan.status}</span>
              </li>
            ))}
          </ul>
        </article>
        <article className="card widget">
          <header className="card-header"><h2>Upcoming Holidays</h2></header>
          <ul className="list-compact">
            {!overview.upcomingHolidays.length ? <li className="empty-hint">No upcoming holidays.</li> : overview.upcomingHolidays.map((item) => (
              <li key={item.holiday.id}>
                <span><strong>{item.holiday.name}</strong><br /><span className="meta">{item.holiday.type}</span></span>
                <span className="meta">{formatShortDate(item.holiday.date)}{item.daysUntil === 0 ? " · Today" : ` · in ${item.daysUntil}d`}</span>
              </li>
            ))}
          </ul>
        </article>
      </div>
    </section>
  );
}

function WeekCard({ title, week, empty }) {
  const none = !week.plans.length && !week.holidays.length;
  return (
    <article className="card widget">
      <header className="card-header">
        <h2>{title}</h2>
        <span className="chip chip-muted">{formatShortDate(week.start)} – {formatShortDate(week.end)}</span>
      </header>
      <div className="widget-body week-summary">
        {none ? <p className="empty-hint">{empty}</p> : (
          <>
            <p className="week-section-label">Planned leave</p>
            {!week.plans.length ? <p className="empty-hint">No planned leave.</p> : (
              <ul className="list-compact">
                {week.plans.map((item) => (
                  <li key={item.plan.id}>
                    <span>
                      <strong>{item.plan.type}</strong> · {formatShortDate(item.plan.startDate)}
                      {item.plan.startDate !== item.plan.endDate ? ` – ${formatShortDate(item.plan.endDate)}` : ""}
                      <br /><span className="meta">{item.plan.reason || item.plan.status || "Planned"} · {item.days} day(s)</span>
                    </span>
                    <span className="meta">{item.plan.status || "Planned"}</span>
                  </li>
                ))}
              </ul>
            )}
            <p className="week-section-label">Holidays</p>
            {!week.holidays.length ? <p className="empty-hint">No holidays.</p> : (
              <ul className="list-compact">
                {week.holidays.map((holiday) => (
                  <li key={holiday.id}>
                    <span><strong>{holiday.name}</strong><br /><span className="meta">{holiday.type || "Holiday"}</span></span>
                    <span className="meta">{formatShortDate(holiday.date)}</span>
                  </li>
                ))}
              </ul>
            )}
          </>
        )}
      </div>
    </article>
  );
}

import { formatDisplayDate } from "../leaveFormat";

const DOW = ["Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"];

export default function LeaveCalendarView({
  calendar,
  year,
  mode,
  today,
  onPrev,
  onNext,
  onToday,
  onMode,
  onDay,
}) {
  if (!calendar) return null;
  const now = new Date();
  const startMonth = mode === "fromCurrent" && year === now.getFullYear() ? now.getMonth() : 0;
  const months = calendar.months.slice(startMonth);
  return (
    <section className="view view-active" aria-labelledby="cal-title">
      <div className="view-header">
        <div>
          <h1 id="cal-title">Calendar</h1>
          <p className="view-subtitle">Yearly view — click any day to plan, apply, or mark holidays</p>
        </div>
        <div className="view-header-actions">
          <button type="button" className="btn btn-ghost" aria-label="Previous year" onClick={onPrev}>‹</button>
          <span className="year-label">{year}</span>
          <button type="button" className="btn btn-ghost" aria-label="Next year" onClick={onNext}>›</button>
          <button type="button" className="btn btn-secondary btn-sm" onClick={onToday}>Today</button>
        </div>
      </div>
      <div className="toolbar cal-toolbar">
        <div className="filter-btns" role="group" aria-label="Calendar months to show">
          <button type="button" className={"btn btn-sm filter-btn" + (mode === "fromCurrent" ? " active" : "")} onClick={() => onMode("fromCurrent")}>From this month</button>
          <button type="button" className={"btn btn-sm filter-btn" + (mode === "all" ? " active" : "")} onClick={() => onMode("all")}>All months</button>
        </div>
      </div>
      <div className="legend" aria-label="Calendar legend">
        <span className="legend-item"><i className="swatch swatch-holiday"></i> Public Holiday</span>
        <span className="legend-item"><i className="swatch swatch-weekend"></i> Weekend</span>
        <span className="legend-item"><i className="swatch swatch-planned"></i> Planned Leave</span>
        <span className="legend-item"><i className="swatch swatch-actual"></i> Actual Leave</span>
        <span className="legend-item"><i className="swatch swatch-sl"></i> Sick Leave (SL)</span>
        <span className="legend-item"><i className="swatch swatch-today"></i> Today</span>
      </div>
      <div className="year-calendar" role="grid" aria-label="Year calendar">
        {months.map((month) => (
          <article key={month.month} className="month-card" aria-label={`${month.name} ${year}`}>
            <h3>{month.name}</h3>
            <div className="month-grid">
              {DOW.map((label) => <div key={label} className="dow">{label}</div>)}
              {Array.from({ length: month.startPad }).map((_, index) => (
                <button key={`pad-${index}`} type="button" className="day-cell empty" tabIndex={-1} disabled />
              ))}
              {month.days.map((day) => {
                const classes = ["day-cell"];
                if (day.weekend) classes.push("weekend");
                if (day.holiday) classes.push("holiday");
                if (day.planned) classes.push("planned");
                if (day.actual) classes.push("actual");
                const leaveType = day.actualRecord?.type || day.plannedRecord?.type;
                if (leaveType === "SL") classes.push("leave-sl");
                if (day.date === today) classes.push("today");
                const title = [formatDisplayDate(day.date)];
                if (day.holiday) title.push(`Holiday: ${day.holidayName}`);
                if (day.actualRecord) title.push(`Actual: ${day.actualRecord.type}${day.actualRecord.halfDay ? " (half)" : ""}`);
                if (day.plannedRecord) title.push(`Planned: ${day.plannedRecord.type} (${day.plannedRecord.status})`);
                if (day.notes) title.push(`Note: ${day.notes}`);
                return (
                  <button
                    key={day.date}
                    type="button"
                    className={classes.join(" ")}
                    title={title.join(" · ")}
                    aria-label={title.join(", ")}
                    onClick={() => onDay(day.date)}
                  >
                    {day.day}
                  </button>
                );
              })}
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}

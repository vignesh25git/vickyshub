import { formatLongDate, medTypeIcon } from "../healthFormat";

export default function HealthScheduleView({
  board,
  slot,
  onSlot,
  onPrev,
  onNext,
  onToday,
  onCheckAllDay,
  onCheckAll,
  onToggle,
  onLog,
  onUndo,
}) {
  if (!board) return null;
  const items = slot === "occasional" ? board.occasional : board[slot] || [];
  const labels = { morning: "Morning", afternoon: "Afternoon", night: "Night" };
  const icons = { morning: "bi-sunrise-fill", afternoon: "bi-sun-fill", night: "bi-moon-stars-fill" };
  const allDone = items.length > 0 && items.every((item) => item.done);
  return (
    <div className="tab-panel active">
      <div className="schedule-date-bar mb-3">
        <button className="btn btn-sm btn-outline-secondary" onClick={onPrev}><i className="bi bi-chevron-left"></i></button>
        <span className="schedule-date-label">{formatLongDate(board.date)}</span>
        <button className="btn btn-sm btn-outline-secondary" onClick={onNext}><i className="bi bi-chevron-right"></i></button>
        <button className="btn btn-sm btn-outline-primary ms-2" onClick={onToday}>Today</button>
        <button className="btn btn-sm btn-success ms-2" onClick={onCheckAllDay}><i className="bi bi-check2-all"></i> Check All Day</button>
      </div>
      <div className="completion-bar-wrap mb-3">
        <div className="pct-label">{board.completionPct}%</div>
        <div className="bar-wrap"><div className="bar-fill" style={{ width: board.completionPct + "%" }}></div></div>
        <div className="bar-text">{board.doneCount} of {board.totalCount} taken{board.today ? " today" : " on this day"}</div>
      </div>
      <div className="sched-tabs">
        <button type="button" className={"sched-tab" + (slot === "morning" ? " active" : "")} onClick={() => onSlot("morning")}><i className="bi bi-sunrise-fill"></i> Morning <span className="sched-tab-count">{board.morningCount}</span></button>
        <button type="button" className={"sched-tab" + (slot === "afternoon" ? " active" : "")} onClick={() => onSlot("afternoon")}><i className="bi bi-sun-fill"></i> Afternoon <span className="sched-tab-count">{board.afternoonCount}</span></button>
        <button type="button" className={"sched-tab" + (slot === "night" ? " active" : "")} onClick={() => onSlot("night")}><i className="bi bi-moon-stars-fill"></i> Night <span className="sched-tab-count">{board.nightCount}</span></button>
        <button type="button" className={"sched-tab occasional" + (slot === "occasional" ? " active" : "")} onClick={() => onSlot("occasional")}><i className="bi bi-question-circle-fill"></i> Occasional <span className="sched-tab-count">{board.occasionalCount}</span></button>
      </div>
      {slot === "occasional" ? (
        !items.length ? <div className="empty-state"><i className="bi bi-question-circle"></i><p>No occasional medicines for this day.</p></div> : (
          <div className="schedule-section">
            <div className="schedule-section-header" style={{ background: "var(--amber-light)", color: "var(--amber)" }}><i className="bi bi-question-circle-fill"></i> Occasional / As Needed</div>
            {items.map((item) => (
              <div className="schedule-med-row" key={item.medId}>
                <i className={"bi " + medTypeIcon(item.type)} style={{ color: "var(--amber)", fontSize: 18, flexShrink: 0 }}></i>
                <span className="med-sched-name">{item.name}{item.strength ? <span className="text-muted fs-12"> {item.strength}</span> : null}</span>
                <span className="med-sched-timing">{item.timing}{item.asNeededCount > 0 ? <> · <strong style={{ color: "var(--amber)" }}>Used {item.asNeededCount}× today</strong></> : null}</span>
                <span className={"med-sched-stock " + item.stockStatus}>{item.stockLabel}</span>
                <button className="btn-primary-custom" style={{ background: "var(--amber)", padding: "5px 12px", fontSize: 12, marginLeft: 4 }} onClick={() => onLog(item)}><i className="bi bi-plus-lg"></i> {item.type === "Test Strip" ? "Log Use" : "Log Dose"}</button>
                {item.asNeededCount > 0 ? <button className="btn-icon danger" style={{ marginLeft: 4 }} onClick={() => onUndo(item)} title="Undo last use"><i className="bi bi-arrow-counterclockwise"></i></button> : null}
              </div>
            ))}
          </div>
        )
      ) : !items.length ? (
        <div className="empty-state"><i className={"bi " + icons[slot]}></i><p>No medicines scheduled for {slot}.</p></div>
      ) : (
        <div className="schedule-section">
          <div className="schedule-section-header">
            <i className={"bi " + icons[slot]}></i> {labels[slot]}
            <button type="button" className="btn-primary-custom" style={{ marginLeft: "auto", padding: "5px 12px", fontSize: 12, background: allDone ? "var(--text-muted)" : "var(--green)" }} onClick={() => onCheckAll(slot)}>
              <i className={"bi " + (allDone ? "bi-x-square" : "bi-check2-all")}></i> {allDone ? "Uncheck All" : "Check All"}
            </button>
          </div>
          {items.map((item) => (
            <div className={"schedule-med-row" + (item.done ? " done" : "")} key={item.medId + item.slot}>
              <input type="checkbox" checked={item.done} onChange={() => onToggle(item)} />
              <span className="med-sched-name">{item.name}{item.strength ? <span className="text-muted fs-12"> {item.strength}</span> : null}{item.frequency === "alternate" ? <span style={{ fontSize: 10, background: "var(--purple-light)", color: "var(--purple)", borderRadius: 12, padding: "1px 7px", marginLeft: 6 }}>Alt Day</span> : null}</span>
              <span className="med-sched-timing">{item.timing} · {item.doseLabel}</span>
              <span className={"med-sched-stock " + item.stockStatus}>{item.stockLabel}</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

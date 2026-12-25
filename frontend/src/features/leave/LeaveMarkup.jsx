export default function LeaveMarkup() {
  return (
    <>
<a className="skip-link" href="#main-content">Skip to content</a>

  {/* ========== Sticky Navigation ========== */}
  <header className="app-header" id="app-header">
    <div className="header-inner">
      <div className="brand">
        <span className="brand-mark" aria-hidden="true">LP</span>
        <div className="brand-text">
          <span className="brand-name">LeavePlanner</span>
          <span className="brand-tagline">Leave Tracking & Planning</span>
        </div>
      </div>

      <nav className="main-nav" id="main-nav" aria-label="Primary">
        <button type="button" className="nav-link active" data-view="dashboard">Dashboard</button>
        <button type="button" className="nav-link" data-view="balances">Balances</button>
        <button type="button" className="nav-link" data-view="calendar">Calendar</button>
        <button type="button" className="nav-link" data-view="planning">Planning</button>
        <button type="button" className="nav-link" data-view="actual">Actual Leaves</button>
        <button type="button" className="nav-link" data-view="holidays">Holidays</button>
        <button type="button" className="nav-link" data-view="reports">Reports</button>
        <button type="button" className="nav-link" data-view="settings">Settings</button>
      </nav>

      <div className="header-actions">
        <button type="button" className="btn btn-secondary btn-sm" id="btn-back-hub">Back to Vickyshub</button>
        <button type="button" className="btn btn-icon" id="btn-theme-toggle" title="Toggle theme" aria-label="Toggle dark mode">
          <span className="icon-sun" aria-hidden="true">☀</span>
          <span className="icon-moon" aria-hidden="true">☾</span>
        </button>
        <button type="button" className="btn btn-primary btn-sm" id="btn-quick-add" title="Quick add leave">
          + Quick Add
        </button>
        <button type="button" className="btn btn-ghost btn-icon nav-toggle" id="btn-nav-toggle" aria-label="Open menu" aria-expanded="false" aria-controls="main-nav">
          ☰
        </button>
      </div>
    </div>
  </header>

  <main id="main-content" className="app-main">

    {/* ========== DASHBOARD ========== */}
    <section className="view view-active" id="view-dashboard" data-view="dashboard" aria-labelledby="dash-title">
      <div className="view-header">
        <div>
          <h1 id="dash-title">Dashboard</h1>
          <p className="view-subtitle" id="dash-subtitle">Leave balances, upcoming plans, holidays, and suggestions</p>
        </div>
        <div className="view-header-meta">
          <span className="chip" id="chip-current-year">Year —</span>
          <span className="chip chip-muted" id="chip-today-status">Today: —</span>
          <span className="chip chip-muted" id="chip-dash-asof">As of —</span>
        </div>
      </div>

      <div className="card-grid balance-grid" id="balance-cards">
        <article className="card balance-card" data-type="cl">
          <header className="card-header">
            <h2>Casual Leave</h2>
            <span className="badge badge-cl">CL</span>
          </header>
          <div className="stat-row">
            <div className="stat"><span className="stat-label">Starting</span><span className="stat-value" id="cl-total">0</span></div>
            <div className="stat"><span className="stat-label">Used since</span><span className="stat-value" id="cl-used">0</span></div>
            <div className="stat accent"><span className="stat-label">Available</span><span className="stat-value" id="cl-available">0</span></div>
          </div>
        </article>

        <article className="card balance-card" data-type="el">
          <header className="card-header">
            <h2>Earned Leave</h2>
            <span className="badge badge-el">EL</span>
          </header>
          <div className="stat-row">
            <div className="stat"><span className="stat-label">Carry fwd</span><span className="stat-value" id="el-carry">0</span></div>
            <div className="stat"><span className="stat-label" id="el-year-label">Current year</span><span className="stat-value" id="el-year">0</span></div>
            <div className="stat"><span className="stat-label">Used EL</span><span className="stat-value" id="el-used">0</span></div>
            <div className="stat accent"><span className="stat-label">Available</span><span className="stat-value" id="el-available">0</span></div>
          </div>
        </article>

        <article className="card balance-card" data-type="sl">
          <header className="card-header">
            <h2>Sick Leave</h2>
            <span className="badge badge-sl">SL</span>
          </header>
          <div className="stat-row">
            <div className="stat"><span className="stat-label">Max</span><span className="stat-value" id="sl-earned">0</span></div>
            <div className="stat"><span className="stat-label">Taken</span><span className="stat-value" id="sl-used">0</span></div>
            <div className="stat accent"><span className="stat-label">Left</span><span className="stat-value" id="sl-available">0</span></div>
          </div>
        </article>

        <article className="card balance-card balance-total" data-type="total">
          <header className="card-header">
            <h2>Total Leave Taken</h2>
            <span className="badge badge-total">Σ</span>
          </header>
          <div className="stat-row taken-grid">
            <div className="stat"><span className="stat-label">CL</span><span className="stat-value" id="taken-cl">0</span></div>
            <div className="stat"><span className="stat-label">EL</span><span className="stat-value" id="taken-el">0</span></div>
            <div className="stat"><span className="stat-label">SL</span><span className="stat-value" id="taken-sl">0</span></div>
            <div className="stat accent"><span className="stat-label">Total</span><span className="stat-value" id="taken-total">0</span></div>
          </div>
        </article>
      </div>

      <article className="card planning-snapshot" id="planning-snapshot" aria-label="Planning snapshot">
        <header className="card-header">
          <h2>Planning from this month</h2>
          <span className="badge badge-el">Live</span>
        </header>
        <div className="planning-snapshot-grid planning-snapshot-grid-3">
          <div className="stat accent">
            <span className="stat-label">Planned EL</span>
            <span className="stat-value" id="dash-plan-el">0</span>
          </div>
          <div className="stat accent">
            <span className="stat-label">Remaining EL (carry fwd)</span>
            <span className="stat-value" id="dash-el-carry-after">0</span>
          </div>
          <div className="stat">
            <span className="stat-label">Remaining EL (current year)</span>
            <span className="stat-value" id="dash-el-year">0</span>
          </div>
        </div>
      </article>

      {/* Widgets row 1 */}
      <div className="card-grid widgets-grid">
        <article className="card widget">
          <header className="card-header">
            <h2>This Week</h2>
            <span className="chip chip-muted" id="this-week-range">—</span>
          </header>
          <div id="this-week-summary" className="widget-body week-summary">
            <p className="empty-hint">Nothing planned this week.</p>
          </div>
        </article>

        <article className="card widget">
          <header className="card-header">
            <h2>Next Week</h2>
            <span className="chip chip-muted" id="next-week-range">—</span>
          </header>
          <div id="next-week-summary" className="widget-body week-summary">
            <p className="empty-hint">Nothing planned next week.</p>
          </div>
        </article>

        <article className="card widget">
          <header className="card-header">
            <h2>This Month Summary</h2>
          </header>
          <div id="month-summary" className="widget-body">
            <p className="empty-hint">No leave activity this month.</p>
          </div>
        </article>
      </div>

      {/* Widgets row 2 */}
      <div className="card-grid widgets-grid widgets-grid-row2">
        <article className="card widget">
          <header className="card-header">
            <h2>Next Holiday Countdown</h2>
          </header>
          <div id="holiday-countdown" className="widget-body countdown">
            <p className="empty-hint">No holidays scheduled.</p>
          </div>
        </article>

        <article className="card widget">
          <header className="card-header">
            <h2>Upcoming Planned Leaves</h2>
          </header>
          <ul id="upcoming-planned" className="list-compact">
            <li className="empty-hint">No upcoming planned leaves.</li>
          </ul>
        </article>

        <article className="card widget">
          <header className="card-header">
            <h2>Upcoming Holidays</h2>
          </header>
          <ul id="upcoming-holidays" className="list-compact">
            <li className="empty-hint">No upcoming holidays.</li>
          </ul>
        </article>
      </div>
    </section>

    {/* ========== BALANCES (line list) ========== */}
    <section className="view" id="view-balances" data-view="balances" aria-labelledby="balances-title" hidden>
      <div className="view-header">
        <div>
          <h1 id="balances-title">Leave Balances</h1>
          <p className="view-subtitle">Current balance by leave type. Edit opening values in Settings.</p>
        </div>
        <div className="view-header-meta">
          <span className="chip" id="chip-bal-year">Year —</span>
          <span className="chip chip-muted" id="chip-bal-asof">As of —</span>
          <button type="button" className="btn btn-secondary btn-sm" id="btn-goto-settings-balances">Edit in Settings</button>
        </div>
      </div>

      <div className="table-wrap">
        <table className="data-table balances-table" id="balances-list-table">
          <thead>
            <tr>
              <th>Leave Name</th>
              <th>Current Balance</th>
              <th>Expiry Date</th>
            </tr>
          </thead>
          <tbody id="balances-list-body">
            <tr className="empty-row"><td colSpan="3">No balances yet. Set opening balances in Settings.</td></tr>
          </tbody>
        </table>
      </div>
      <p className="card-hint balances-list-hint" id="balances-list-hint"></p>
    </section>

    {/* ========== CALENDAR ========== */}
    <section className="view" id="view-calendar" data-view="calendar" aria-labelledby="cal-title" hidden>
      <div className="view-header">
        <div>
          <h1 id="cal-title">Calendar</h1>
          <p className="view-subtitle">Yearly view — click any day to plan, apply, or mark holidays</p>
        </div>
        <div className="view-header-actions">
          <button type="button" className="btn btn-ghost" id="btn-cal-prev-year" aria-label="Previous year">‹</button>
          <span className="year-label" id="cal-year-label">2026</span>
          <button type="button" className="btn btn-ghost" id="btn-cal-next-year" aria-label="Next year">›</button>
          <button type="button" className="btn btn-secondary btn-sm" id="btn-cal-today">Today</button>
        </div>
      </div>

      <div className="toolbar cal-toolbar">
        <div className="filter-btns" id="cal-month-mode" role="group" aria-label="Calendar months to show">
          <button type="button" className="btn btn-sm filter-btn active" data-cal-mode="fromCurrent">From this month</button>
          <button type="button" className="btn btn-sm filter-btn" data-cal-mode="all">All months</button>
        </div>
      </div>

      <div className="legend" id="cal-legend" aria-label="Calendar legend">
        <span className="legend-item"><i className="swatch swatch-holiday"></i> Public Holiday</span>
        <span className="legend-item"><i className="swatch swatch-weekend"></i> Weekend</span>
        <span className="legend-item"><i className="swatch swatch-planned"></i> Planned Leave</span>
        <span className="legend-item"><i className="swatch swatch-actual"></i> Actual Leave</span>
        <span className="legend-item"><i className="swatch swatch-sl"></i> Sick Leave (SL)</span>
        <span className="legend-item"><i className="swatch swatch-today"></i> Today</span>
      </div>

      <div className="year-calendar" id="year-calendar" role="grid" aria-label="Year calendar"></div>
    </section>

    {/* ========== LEAVE PLANNING ========== */}
    <section className="view" id="view-planning" data-view="planning" aria-labelledby="plan-title" hidden>
      <div className="view-header">
        <div>
          <h1 id="plan-title">Leave Planning</h1>
          <p className="view-subtitle">Create and manage planned leaves</p>
        </div>
        <div className="view-header-meta plan-live-meta">
          <span className="chip" id="plan-chip-el">Planned EL: 0</span>
          <span className="chip" id="plan-chip-carry-after">Carry left: 0</span>
          <span className="chip chip-muted" id="plan-chip-year">Current year left: 0</span>
          <button type="button" className="btn btn-primary" id="btn-new-planned">+ Plan Leave</button>
        </div>
      </div>

      <div className="toolbar">
        <label className="search-field">
          <span className="sr-only">Search planned leaves</span>
          <input type="search" id="plan-search" placeholder="Search by reason or type…" />
        </label>
        <div className="filter-btns" id="plan-filter-status" role="group" aria-label="Filter by status">
          <button type="button" className="btn btn-sm filter-btn active" data-plan-status="all">All</button>
          <button type="button" className="btn btn-sm filter-btn" data-plan-status="Planned">Planned</button>
          <button type="button" className="btn btn-sm filter-btn" data-plan-status="Approved">Approved</button>
          <button type="button" className="btn btn-sm filter-btn" data-plan-status="Taken">Taken</button>
          <button type="button" className="btn btn-sm filter-btn" data-plan-status="Not Taken">Not Taken</button>
          <button type="button" className="btn btn-sm filter-btn" data-plan-status="Cancelled">Cancelled</button>
        </div>
        <div className="filter-btns" id="plan-filter-type" role="group" aria-label="Filter by leave type">
          <button type="button" className="btn btn-sm filter-btn active" data-plan-type="all">All</button>
          <button type="button" className="btn btn-sm filter-btn" data-plan-type="CL">CL</button>
          <button type="button" className="btn btn-sm filter-btn" data-plan-type="EL">EL</button>
          <button type="button" className="btn btn-sm filter-btn" data-plan-type="SL">SL</button>
        </div>
      </div>

      <div className="table-wrap table-wrap-fit">
        <table className="data-table data-table-fit" id="planned-leaves-table">
          <thead>
            <tr>
              <th>Start</th>
              <th>End</th>
              <th>Type</th>
              <th>Days</th>
              <th>Working</th>
              <th>Holiday</th>
              <th>Weekend</th>
              <th>Balance</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody id="planned-leaves-body">
            <tr className="empty-row"><td colSpan="10">No planned leaves yet.</td></tr>
          </tbody>
        </table>
      </div>
      <div className="table-totals" id="plan-totals" aria-live="polite">
        <span>Plans: <strong id="plan-total-count">0</strong></span>
        <span>Working days: <strong id="plan-total-working">0</strong></span>
        <span>CL: <strong id="plan-total-cl">0</strong></span>
        <span>EL: <strong id="plan-total-el">0</strong></span>
        <span>SL: <strong id="plan-total-sl">0</strong></span>
      </div>
    </section>

    {/* ========== ACTUAL LEAVES ========== */}
    <section className="view" id="view-actual" data-view="actual" aria-labelledby="actual-title" hidden>
      <div className="view-header">
        <div>
          <h1 id="actual-title">Actual Leaves</h1>
          <p className="view-subtitle">Record leaves taken — balances update automatically</p>
        </div>
        <button type="button" className="btn btn-primary" id="btn-new-actual">+ Apply Leave</button>
      </div>

      <div className="toolbar">
        <label className="search-field">
          <span className="sr-only">Search actual leaves</span>
          <input type="search" id="actual-search" placeholder="Search by reason or type…" />
        </label>
        <div className="filter-btns" id="actual-filter-type" role="group" aria-label="Filter by leave type">
          <button type="button" className="btn btn-sm filter-btn active" data-actual-type="all">All</button>
          <button type="button" className="btn btn-sm filter-btn" data-actual-type="CL">CL</button>
          <button type="button" className="btn btn-sm filter-btn" data-actual-type="EL">EL</button>
          <button type="button" className="btn btn-sm filter-btn" data-actual-type="SL">SL</button>
        </div>
      </div>

      <div className="table-wrap">
        <table className="data-table" id="actual-leaves-table">
          <thead>
            <tr>
              <th>Date</th>
              <th>Type</th>
              <th>Half Day</th>
              <th>Days</th>
              <th>Reason</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody id="actual-leaves-body">
            <tr className="empty-row"><td colSpan="6">No actual leaves recorded.</td></tr>
          </tbody>
        </table>
      </div>
      <div className="table-totals" id="actual-totals" aria-live="polite">
        <span>Entries: <strong id="actual-total-count">0</strong></span>
        <span>Days: <strong id="actual-total-days">0</strong></span>
        <span>CL: <strong id="actual-total-cl">0</strong></span>
        <span>EL: <strong id="actual-total-el">0</strong></span>
        <span>SL: <strong id="actual-total-sl">0</strong></span>
      </div>
    </section>

    {/* ========== HOLIDAYS ========== */}
    <section className="view" id="view-holidays" data-view="holidays" aria-labelledby="holidays-title" hidden>
      <div className="view-header">
        <div>
          <h1 id="holidays-title">Holiday Management</h1>
          <p className="view-subtitle">Maintain yearly public holidays and optional days off</p>
        </div>
        <div className="view-header-actions">
          <button type="button" className="btn btn-secondary" id="btn-import-holidays">Import</button>
          <button type="button" className="btn btn-primary" id="btn-new-holiday">+ Add Holiday</button>
        </div>
      </div>

      <div className="toolbar">
        <label className="search-field">
          <span className="sr-only">Search holidays</span>
          <input type="search" id="holiday-search" placeholder="Search holidays…" />
        </label>
        <select id="holiday-filter-type" aria-label="Filter by holiday type">
          <option value="all">All types</option>
          <option value="National Holiday">National Holiday</option>
          <option value="Festival">Festival</option>
          <option value="Optional Holiday">Optional Holiday</option>
          <option value="Weekend">Weekend</option>
        </select>
      </div>

      <div className="table-wrap">
        <table className="data-table" id="holidays-table">
          <thead>
            <tr>
              <th>Date</th>
              <th>Name</th>
              <th>Type</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody id="holidays-body">
            <tr className="empty-row"><td colSpan="4">No holidays added.</td></tr>
          </tbody>
        </table>
      </div>
    </section>

    {/* ========== REPORTS ========== */}
    <section className="view" id="view-reports" data-view="reports" aria-labelledby="reports-title" hidden>
      <div className="view-header">
        <div>
          <h1 id="reports-title">Reports &amp; Charts</h1>
          <p className="view-subtitle">Usage insights, trends, and future balance forecast</p>
        </div>
      </div>

      <div className="reports-tabs" role="tablist" aria-label="Report sections">
        <button type="button" className="tab active" role="tab" aria-selected="true" data-report="monthly">Monthly Report</button>
        <button type="button" className="tab" role="tab" aria-selected="false" data-report="yearly">Yearly Summary</button>
        <button type="button" className="tab" role="tab" aria-selected="false" data-report="usage">Usage by Type</button>
        <button type="button" className="tab" role="tab" aria-selected="false" data-report="planned-vs-actual">Planned vs Actual</button>
        <button type="button" className="tab" role="tab" aria-selected="false" data-report="holidays">Holiday Summary</button>
        <button type="button" className="tab" role="tab" aria-selected="false" data-report="trend">Balance Trend</button>
        <button type="button" className="tab" role="tab" aria-selected="false" data-report="forecast">Future Forecast</button>
      </div>

      <div className="card-grid charts-grid">
        <article className="card chart-card">
          <header className="card-header"><h2>Leave Usage</h2></header>
          <canvas id="chart-pie" width="320" height="240" aria-label="Pie chart of leave usage"></canvas>
        </article>
        <article className="card chart-card">
          <header className="card-header"><h2>Planned vs Actual</h2></header>
          <canvas id="chart-planned-actual" width="400" height="240" aria-label="Planned versus actual leave days by month"></canvas>
        </article>
        <article className="card chart-card chart-wide">
          <header className="card-header"><h2>Monthly Leave Days</h2></header>
          <canvas id="chart-bar" width="720" height="300" aria-label="Monthly leave days bar chart"></canvas>
        </article>
      </div>

      <article className="card report-panel">
        <header className="card-header">
          <h2 id="report-panel-title">Monthly Leave Report</h2>
        </header>
        <div id="report-panel-body" className="report-body">
          <p className="empty-hint">Select a report tab to view details.</p>
        </div>
      </article>
    </section>

    {/* ========== SETTINGS ========== */}
    <section className="view" id="view-settings" data-view="settings" aria-labelledby="settings-title" hidden>
      <div className="view-header">
        <div>
          <h1 id="settings-title">Settings</h1>
          <p className="view-subtitle">Leave policy, theme, and saved data</p>
        </div>
      </div>

      <form id="settings-form" className="settings-form" noValidate>
        <div className="settings-rows" id="settings-rows">
          <div className="card settings-row" data-settings-section="clel">
            <span className="settings-row-title">My Available Leave Balances (CL &amp; EL)</span>
            <div className="settings-title-actions">
              <button type="button" className="btn btn-sm btn-secondary" data-settings-view="clel">View</button>
              <button type="button" className="btn btn-sm btn-primary" data-settings-edit="clel">Edit</button>
            </div>
          </div>
          <div className="card settings-row" data-settings-section="sl">
            <span className="settings-row-title">Sick Leave (SL)</span>
            <div className="settings-title-actions">
              <button type="button" className="btn btn-sm btn-secondary" data-settings-view="sl">View</button>
              <button type="button" className="btn btn-sm btn-primary" data-settings-edit="sl">Edit</button>
            </div>
          </div>
          <div className="card settings-row" data-settings-section="policy">
            <span className="settings-row-title">Leave Policy</span>
            <div className="settings-title-actions">
              <button type="button" className="btn btn-sm btn-secondary" data-settings-view="policy">View</button>
              <button type="button" className="btn btn-sm btn-primary" data-settings-edit="policy">Edit</button>
            </div>
          </div>
          <div className="card settings-row" data-settings-section="appearance">
            <span className="settings-row-title">Weekends &amp; Appearance</span>
            <div className="settings-title-actions">
              <button type="button" className="btn btn-sm btn-secondary" data-settings-view="appearance">View</button>
              <button type="button" className="btn btn-sm btn-primary" data-settings-edit="appearance">Edit</button>
            </div>
          </div>
        </div>

        <div className="card settings-card settings-data-card" id="settings-data-card">
          <header className="card-header">
            <h2>Data Management</h2>
          </header>
          <div className="btn-row" id="settings-data-actions">
            <button type="button" className="btn btn-secondary" id="btn-load-backup" hidden>Load old backup</button>
            <button type="button" className="btn btn-danger" id="btn-reset-data">Reset Data</button>
          </div>
          <input type="file" id="import-file-input" accept="application/json,.json" hidden />
          <input type="file" id="import-holidays-input" accept="application/json,.json" hidden />
          <p className="help-text" id="data-mgmt-help">
            Leave data is saved for the signed-in person.
          </p>
          <p className="card-hint" id="backup-status" hidden></p>
        </div>

        <div id="settings-fields-store" className="settings-fields-store" hidden>
          <div id="settings-fields-clel" className="settings-fields-block" data-title="My Available Leave Balances (CL & EL)">
            <p className="help-text">
              For EL from year start: set as-of <strong>Jan 1</strong>, carry forward (e.g. 18), and this year <strong>0</strong>.
              EL auto-adds <strong id="opening-el-rate">1.5</strong>/month after that date. Usage is FIFO (carry first).
            </p>
            <div className="form-grid opening-grid">
              <label>As of date <input type="date" id="setting-opening-asof" required /></label>
              <label>Casual Leave available <input type="number" id="setting-opening-cl" min="0" step="0.5" required /></label>
              <label>EL carry forward available <input type="number" id="setting-opening-el-carry" min="0" step="0.5" required /></label>
              <label>EL this year available <input type="number" id="setting-opening-el-year" min="0" step="0.5" required /></label>
            </div>
          </div>

          <div id="settings-fields-sl" className="settings-fields-block" data-title="Sick Leave (SL)">
            <p className="help-text">
              Enter office SL balance as of a date. Past SL already in that number is not deducted again.
              Accrual auto-adds on each month-start while under max.
            </p>
            <div className="form-grid opening-grid">
              <label>SL available (office balance) <input type="number" id="setting-opening-sl" min="0" step="0.5" required /></label>
              <label>SL as of date <input type="date" id="setting-opening-sl-asof" required /></label>
              <label>Monthly SL accrual <input type="number" id="setting-sl-accrual" name="slAccrual" min="0" step="0.1" required /></label>
              <label>Maximum SL balance <input type="number" id="setting-sl-max" name="slMax" min="0" step="0.5" required /></label>
            </div>
            <p className="help-text" id="sl-accrual-hint">
              Example: available <strong>18</strong> as of today — next month adds
              <span id="sl-accrual-hint-rate">0.5</span> if under max.
            </p>
          </div>

          <div id="settings-fields-policy" className="settings-fields-block" data-title="Leave Policy">
            <div className="form-grid">
              <label>Year <input type="number" id="setting-year" name="year" min="2000" max="2100" required /></label>
              <label>CL allocation (days/year) <input type="number" id="setting-cl" name="clAllocation" min="0" step="0.5" required /></label>
              <label>Monthly EL accrual <input type="number" id="setting-el-accrual" name="elAccrual" min="0" step="0.1" required /></label>
              <label>EL carry forward
                <select id="setting-carry-forward" name="carryForward">
                  <option value="true">Enabled</option>
                  <option value="false">Disabled</option>
                </select>
              </label>
            </div>
          </div>

          <div id="settings-fields-appearance" className="settings-fields-block" data-title="Weekends & Appearance">
            <div className="form-grid">
              <fieldset className="inline-fieldset">
                <legend className="sub-legend">Weekend days</legend>
                <label className="check"><input type="checkbox" name="weekend" value="0" /> Sunday</label>
                <label className="check"><input type="checkbox" name="weekend" value="1" /> Monday</label>
                <label className="check"><input type="checkbox" name="weekend" value="2" /> Tuesday</label>
                <label className="check"><input type="checkbox" name="weekend" value="3" /> Wednesday</label>
                <label className="check"><input type="checkbox" name="weekend" value="4" /> Thursday</label>
                <label className="check"><input type="checkbox" name="weekend" value="5" /> Friday</label>
                <label className="check"><input type="checkbox" name="weekend" value="6" /> Saturday</label>
              </fieldset>
              <label>Theme
                <select id="setting-theme" name="theme">
                  <option value="light">Light</option>
                  <option value="dark">Dark</option>
                  <option value="system">System</option>
                </select>
              </label>
              <label>Holiday color <input type="color" id="setting-color-holiday" name="colorHoliday" value="#15803d" /></label>
              <label>Planned leave color <input type="color" id="setting-color-planned" name="colorPlanned" value="#3498db" /></label>
              <label>Actual leave color <input type="color" id="setting-color-actual" name="colorActual" value="#9b59b6" /></label>
            </div>
          </div>
        </div>
      </form>
    </section>
  </main>

  {/* ========== Settings Section Modal ========== */}
  <div className="modal" id="modal-settings" hidden role="dialog" aria-modal="true" aria-labelledby="modal-settings-title">
    <div className="modal-backdrop" data-close="modal-settings"></div>
    <div className="modal-panel modal-panel-settings">
      <header className="modal-header">
        <h2 id="modal-settings-title">Settings</h2>
        <button type="button" className="btn btn-icon" data-close="modal-settings" aria-label="Close">×</button>
      </header>
      <div className="modal-body" id="modal-settings-body"></div>
      <div className="modal-footer btn-row" id="modal-settings-footer">
        <button type="button" className="btn btn-ghost" data-close="modal-settings">Close</button>
        <button type="button" className="btn btn-primary" id="btn-settings-section-save" hidden>Save</button>
      </div>
    </div>
  </div>

  {/* ========== Day Action Modal ========== */}
  <div className="modal" id="modal-day" hidden role="dialog" aria-modal="true" aria-labelledby="modal-day-title">
    <div className="modal-backdrop" data-close="modal-day"></div>
    <div className="modal-panel">
      <header className="modal-header">
        <h2 id="modal-day-title">Day actions</h2>
        <button type="button" className="btn btn-icon" data-close="modal-day" aria-label="Close">×</button>
      </header>
      <div className="modal-body">
        <p className="modal-date" id="modal-day-date">—</p>
        <p className="modal-meta" id="modal-day-meta"></p>
        <label className="full-width">
          Notes
          <textarea id="modal-day-notes" rows="3" placeholder="Optional notes for this day…"></textarea>
        </label>
        <div className="btn-row wrap">
          <button type="button" className="btn btn-secondary" id="modal-btn-holiday">Mark as Holiday</button>
          <button type="button" className="btn btn-secondary" id="modal-btn-plan">Plan Leave</button>
          <button type="button" className="btn btn-primary" id="modal-btn-apply">Apply Leave</button>
          <button type="button" className="btn btn-danger" id="modal-btn-remove">Remove Leave</button>
        </div>
      </div>
    </div>
  </div>

  {/* ========== Plan Leave Modal ========== */}
  <div className="modal" id="modal-plan" hidden role="dialog" aria-modal="true" aria-labelledby="modal-plan-title">
    <div className="modal-backdrop" data-close="modal-plan"></div>
    <div className="modal-panel">
      <header className="modal-header">
        <h2 id="modal-plan-title">Plan Leave</h2>
        <button type="button" className="btn btn-icon" data-close="modal-plan" aria-label="Close">×</button>
      </header>
      <form id="form-plan" className="modal-body" noValidate>
        <input type="hidden" id="plan-id" />
        <div className="form-grid">
          <label>
            Start Date
            <input type="date" id="plan-start" required />
          </label>
          <label>
            End Date
            <input type="date" id="plan-end" required />
          </label>
          <label>
            Leave Type
            <select id="plan-type" required>
              <option value="CL">Casual Leave (CL)</option>
              <option value="EL">Earned Leave (EL)</option>
              <option value="SL">Sick Leave (SL)</option>
            </select>
          </label>
          <label>
            Status
            <select id="plan-status" required>
              <option value="Planned">Planned</option>
              <option value="Approved">Approved</option>
              <option value="Taken">Taken</option>
              <option value="Not Taken">Not Taken</option>
              <option value="Cancelled">Cancelled</option>
            </select>
          </label>
          <label className="check full-width">
            <input type="checkbox" id="plan-half-day" />
            Half Day
          </label>
          <label className="full-width">
            Reason
            <textarea id="plan-reason" rows="2" placeholder="Reason for leave…"></textarea>
          </label>
        </div>
        <div className="calc-preview" id="plan-preview" aria-live="polite">
          <div><span>Total days</span><strong id="plan-preview-days">0</strong></div>
          <div><span>Working days</span><strong id="plan-preview-working">0</strong></div>
          <div><span>Holiday overlap</span><strong id="plan-preview-holidays">0</strong></div>
          <div><span>Weekend overlap</span><strong id="plan-preview-weekends">0</strong></div>
          <div><span>Predicted balance after</span><strong id="plan-preview-balance">—</strong></div>
        </div>
        <p className="form-warning" id="plan-warning" hidden></p>
        <div className="form-actions form-actions-plan">
          <button type="button" className="btn btn-ghost" data-close="modal-plan">Cancel</button>
          <button type="button" className="btn btn-secondary" id="modal-plan-not-taken" hidden>Mark Not Taken</button>
          <button type="button" className="btn btn-primary" id="modal-plan-taken" hidden>Mark Taken</button>
          <button type="submit" className="btn btn-primary">Save Plan</button>
        </div>
      </form>
    </div>
  </div>

  {/* ========== Apply Leave Modal ========== */}
  <div className="modal" id="modal-actual" hidden role="dialog" aria-modal="true" aria-labelledby="modal-actual-title">
    <div className="modal-backdrop" data-close="modal-actual"></div>
    <div className="modal-panel">
      <header className="modal-header">
        <h2 id="modal-actual-title">Apply Leave</h2>
        <button type="button" className="btn btn-icon" data-close="modal-actual" aria-label="Close">×</button>
      </header>
      <form id="form-actual" className="modal-body" noValidate>
        <input type="hidden" id="actual-id" />
        <div className="form-grid">
          <label>
            Date
            <input type="date" id="actual-date" required />
          </label>
          <label>
            Leave Type
            <select id="actual-type" required>
              <option value="CL">Casual Leave (CL)</option>
              <option value="EL">Earned Leave (EL)</option>
              <option value="SL">Sick Leave (SL)</option>
            </select>
          </label>
          <label className="check full-width">
            <input type="checkbox" id="actual-half-day" />
            Half Day
          </label>
          <label className="full-width">
            Reason
            <textarea id="actual-reason" rows="2" placeholder="Reason for leave…"></textarea>
          </label>
        </div>
        <p className="form-warning" id="actual-warning" hidden></p>
        <div className="form-actions">
          <button type="button" className="btn btn-ghost" data-close="modal-actual">Cancel</button>
          <button type="submit" className="btn btn-primary">Save Leave</button>
        </div>
      </form>
    </div>
  </div>

  {/* ========== Holiday Modal ========== */}
  <div className="modal" id="modal-holiday" hidden role="dialog" aria-modal="true" aria-labelledby="modal-holiday-title">
    <div className="modal-backdrop" data-close="modal-holiday"></div>
    <div className="modal-panel">
      <header className="modal-header">
        <h2 id="modal-holiday-title">Add Holiday</h2>
        <button type="button" className="btn btn-icon" data-close="modal-holiday" aria-label="Close">×</button>
      </header>
      <form id="form-holiday" className="modal-body" noValidate>
        <input type="hidden" id="holiday-id" />
        <div className="form-grid">
          <label>
            Holiday Name
            <input type="text" id="holiday-name" required maxLength="120" />
          </label>
          <label>
            Date
            <input type="date" id="holiday-date" required />
          </label>
          <label className="full-width">
            Type
            <select id="holiday-type" required>
              <option value="National Holiday">National Holiday</option>
              <option value="Festival">Festival</option>
              <option value="Optional Holiday">Optional Holiday</option>
              <option value="Weekend">Weekend</option>
            </select>
          </label>
        </div>
        <div className="form-actions">
          <button type="button" className="btn btn-ghost" data-close="modal-holiday">Cancel</button>
          <button type="submit" className="btn btn-primary">Save Holiday</button>
        </div>
      </form>
    </div>
  </div>

  {/* ========== Toast / Alerts ========== */}
  <div className="toast-region" id="toast-region" aria-live="polite" aria-relevant="additions"></div>

  <footer className="app-footer">
    <p>LeavePlanner — saved for the signed-in person.</p>
  </footer>
    </>
  );
}

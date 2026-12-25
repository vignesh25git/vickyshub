const WEEKDAYS = [
  [0, "Sunday"], [1, "Monday"], [2, "Tuesday"], [3, "Wednesday"],
  [4, "Thursday"], [5, "Friday"], [6, "Saturday"],
];

export default function LeaveSettingsModal({ section, mode, settings, onChange, onClose, onSave }) {
  if (!section || !settings) return null;
  const opening = settings.openingBalances || {};
  const colors = settings.colors || {};
  const readOnly = mode === "view";
  const title = {
    clel: "My Available Leave Balances (CL & EL)",
    sl: "Sick Leave (SL)",
    policy: "Leave Policy",
    appearance: "Weekends & Appearance",
  }[section];
  function setOpening(patch) {
    onChange({ ...settings, openingBalances: { ...opening, ...patch } });
  }
  return (
    <div className="modal" role="dialog" aria-modal="true" aria-labelledby="modal-settings-title">
      <div className="modal-backdrop" onClick={onClose}></div>
      <div className="modal-panel modal-panel-settings">
        <header className="modal-header">
          <h2 id="modal-settings-title">{title}</h2>
          <button type="button" className="btn btn-icon" aria-label="Close" onClick={onClose}>×</button>
        </header>
        <div className="modal-body">
          {section === "clel" ? (
            <>
              <p className="help-text">For EL from year start: set as-of Jan 1, carry forward, and this year 0. EL auto-adds {settings.elAccrual}/month after that date. Usage is FIFO (carry first).</p>
              <div className="form-grid opening-grid">
                <label>As of date <input type="date" disabled={readOnly} value={opening.asOf || ""} onChange={(e) => setOpening({ asOf: e.target.value })} /></label>
                <label>Casual Leave available <input type="number" min="0" step="0.5" disabled={readOnly} value={opening.clAvailable ?? 0} onChange={(e) => setOpening({ clAvailable: Number(e.target.value) })} /></label>
                <label>EL carry forward available <input type="number" min="0" step="0.5" disabled={readOnly} value={opening.elCarry ?? 0} onChange={(e) => setOpening({ elCarry: Number(e.target.value) })} /></label>
                <label>EL this year available <input type="number" min="0" step="0.5" disabled={readOnly} value={opening.elYear ?? 0} onChange={(e) => setOpening({ elYear: Number(e.target.value) })} /></label>
              </div>
            </>
          ) : null}
          {section === "sl" ? (
            <>
              <p className="help-text">Enter office SL balance as of a date. Past SL already in that number is not deducted again. Accrual auto-adds on each month-start while under max.</p>
              <div className="form-grid opening-grid">
                <label>SL available (office balance) <input type="number" min="0" step="0.5" disabled={readOnly} value={opening.slAvailable ?? 0} onChange={(e) => setOpening({ slAvailable: Number(e.target.value) })} /></label>
                <label>SL as of date <input type="date" disabled={readOnly} value={opening.slAsOf || ""} onChange={(e) => setOpening({ slAsOf: e.target.value })} /></label>
                <label>Monthly SL accrual <input type="number" min="0" step="0.1" disabled={readOnly} value={settings.slAccrual} onChange={(e) => onChange({ ...settings, slAccrual: Number(e.target.value) })} /></label>
                <label>Maximum SL balance <input type="number" min="0" step="0.5" disabled={readOnly} value={settings.slMax} onChange={(e) => onChange({ ...settings, slMax: Number(e.target.value) })} /></label>
              </div>
            </>
          ) : null}
          {section === "policy" ? (
            <div className="form-grid">
              <label>Year <input type="number" min="2000" max="2100" disabled={readOnly} value={settings.year} onChange={(e) => onChange({ ...settings, year: Number(e.target.value) })} /></label>
              <label>CL allocation (days/year) <input type="number" min="0" step="0.5" disabled={readOnly} value={settings.clAllocation} onChange={(e) => onChange({ ...settings, clAllocation: Number(e.target.value) })} /></label>
              <label>Monthly EL accrual <input type="number" min="0" step="0.1" disabled={readOnly} value={settings.elAccrual} onChange={(e) => onChange({ ...settings, elAccrual: Number(e.target.value) })} /></label>
              <label>EL carry forward
                <select disabled={readOnly} value={String(settings.carryForward)} onChange={(e) => onChange({ ...settings, carryForward: e.target.value === "true" })}>
                  <option value="true">Enabled</option>
                  <option value="false">Disabled</option>
                </select>
              </label>
            </div>
          ) : null}
          {section === "appearance" ? (
            <div className="form-grid">
              <fieldset className="inline-fieldset">
                <legend className="sub-legend">Weekend days</legend>
                {WEEKDAYS.map(([value, label]) => (
                  <label key={value} className="check">
                    <input
                      type="checkbox"
                      disabled={readOnly}
                      checked={(settings.weekends || []).includes(value)}
                      onChange={(e) => {
                        const next = new Set(settings.weekends || []);
                        if (e.target.checked) next.add(value); else next.delete(value);
                        onChange({ ...settings, weekends: [...next].sort((a, b) => a - b) });
                      }}
                    />
                    {label}
                  </label>
                ))}
              </fieldset>
              <label>Theme
                <select disabled={readOnly} value={settings.theme} onChange={(e) => onChange({ ...settings, theme: e.target.value })}>
                  <option value="light">Light</option>
                  <option value="dark">Dark</option>
                  <option value="system">System</option>
                </select>
              </label>
              <label>Holiday color <input type="color" disabled={readOnly} value={colors.holiday || "#15803d"} onChange={(e) => onChange({ ...settings, colors: { ...colors, holiday: e.target.value } })} /></label>
              <label>Planned leave color <input type="color" disabled={readOnly} value={colors.planned || "#2563eb"} onChange={(e) => onChange({ ...settings, colors: { ...colors, planned: e.target.value } })} /></label>
              <label>Actual leave color <input type="color" disabled={readOnly} value={colors.actual || "#7c3aed"} onChange={(e) => onChange({ ...settings, colors: { ...colors, actual: e.target.value } })} /></label>
            </div>
          ) : null}
        </div>
        <div className="modal-footer btn-row">
          <button type="button" className="btn btn-ghost" onClick={onClose}>Close</button>
          {readOnly ? null : <button type="button" className="btn btn-primary" onClick={onSave}>Save</button>}
        </div>
      </div>
    </div>
  );
}

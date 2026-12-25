const SECTIONS = [
  ["clel", "My Available Leave Balances (CL & EL)"],
  ["sl", "Sick Leave (SL)"],
  ["policy", "Leave Policy"],
  ["appearance", "Weekends & Appearance"],
];

export default function LeaveSettingsView({ empty, onView, onEdit, onLoadBackup, onReset, onExport }) {
  return (
    <section className="view view-active" aria-labelledby="settings-title">
      <div className="view-header">
        <div>
          <h1 id="settings-title">Settings</h1>
          <p className="view-subtitle">Leave policy, theme, and saved data</p>
        </div>
      </div>
      <div className="settings-form">
        <div className="settings-rows">
          {SECTIONS.map(([id, title]) => (
            <div key={id} className="card settings-row">
              <span className="settings-row-title">{title}</span>
              <div className="settings-title-actions">
                <button type="button" className="btn btn-sm btn-secondary" onClick={() => onView(id)}>View</button>
                <button type="button" className="btn btn-sm btn-primary" onClick={() => onEdit(id)}>Edit</button>
              </div>
            </div>
          ))}
        </div>
        <div className="card settings-card settings-data-card">
          <header className="card-header"><h2>Data Management</h2></header>
          <div className="btn-row">
            {empty ? <button type="button" className="btn btn-secondary" onClick={onLoadBackup}>Load old backup</button> : null}
            <button type="button" className="btn btn-secondary" onClick={onExport}>Export</button>
            <button type="button" className="btn btn-danger" onClick={onReset}>Reset Data</button>
          </div>
          <p className="help-text">Leave data is saved for the signed-in person.</p>
        </div>
      </div>
    </section>
  );
}

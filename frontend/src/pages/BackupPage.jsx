import { useState } from "react";

const trackers = [
  { id: "personal", name: "Personal", path: "/api/personal/export", file: "personal-backup.json" },
  { id: "health", name: "Mother's Health", path: "/api/mothers-health/export", file: "health-backup.json" },
  { id: "tax", name: "Tax", path: "/api/tax/export", file: "tax-backup.json" },
  { id: "grocery", name: "Grocery", path: "/api/grocery/export", file: "grocery-backup.json" },
  { id: "leave", name: "Leave", path: "/api/leave/export", file: "leave-backup.json" },
];

export default function BackupPage() {
  const [message, setMessage] = useState("");

  async function download(tracker) {
    setMessage("");
    try {
      const response = await fetch(tracker.path, { credentials: "include" });
      if (!response.ok) {
        throw new Error("Could not export " + tracker.name);
      }
      const blob = await response.blob();
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = tracker.file;
      link.click();
      URL.revokeObjectURL(url);
      setMessage(tracker.name + " export downloaded.");
    } catch (err) {
      setMessage(err.message || "Could not export");
    }
  }

  return (
    <section className="plain-page">
      <div className="pagehead">
        <div>
          <h2>Backup &amp; Restore</h2>
          <p>Download one tracker at a time. Each login keeps its own records.</p>
        </div>
      </div>
      <div className="stub">
        Open a tracker and use Load old backup only when that tracker is still empty. After your records are in, day-to-day changes stay saved for this login.
      </div>
      <div className="cards" style={{ marginTop: 16 }}>
        {trackers.map((tracker) => (
          <article key={tracker.id} className="card">
            <h3>{tracker.name}</h3>
            <p>Export this tracker for the signed-in person.</p>
            <button type="button" onClick={() => download(tracker)}>Export {tracker.name}</button>
          </article>
        ))}
      </div>
      {message && <p className="stub" style={{ marginTop: 16 }}>{message}</p>}
    </section>
  );
}

import { useState } from "react";

export default function PersonalSettingsView({ settings, onSave }) {
  const categories = settings?.categories || [];
  const [subCat, setSubCat] = useState(categories[0] || "");
  const [newCategory, setNewCategory] = useState("");
  const [newSub, setNewSub] = useState("");
  const [newMode, setNewMode] = useState("");
  const activeCat = subCat || categories[0] || "";
  const subs = (settings?.subcategories || {})[activeCat] || [];

  function save(next) {
    onSave({ ...settings, ...next });
  }

  return (
    <section className="view active">
      <div className="page-header"><div><h1>Settings</h1><p>Manage the categories, subcategories, and payment modes used across Expenses</p></div></div>
      <div className="card" style={{ marginBottom: 16 }}>
        <h2 className="section-title" style={{ margin: "0 0 4px" }}>Categories</h2>
        <p className="muted" style={{ margin: "0 0 12px" }}>Used on the Expense form and everywhere expenses are grouped.</p>
        <div className="filters" style={{ marginBottom: 12 }}>
          <input value={newCategory} onChange={(e) => setNewCategory(e.target.value)} placeholder="New category name" style={{ flex: 1 }} />
          <button className="btn btn-primary" onClick={() => { const v = newCategory.trim(); if (!v) return; save({ categories: [...categories, v], subcategories: { ...(settings.subcategories || {}), [v]: settings.subcategories?.[v] || [] } }); setNewCategory(""); }}>+ Add</button>
        </div>
        <div className="chip-row">
          {categories.map((name) => (
            <span className="chip" key={name}>{name}
              <button title="Rename" onClick={() => { const next = (prompt("Rename category", name) || "").trim(); if (!next || next === name) return; save({ categories: categories.map((item) => item === name ? next : item), subcategories: renameKey(settings.subcategories, name, next) }); }}>✎</button>
              <button title="Remove" onClick={() => save({ categories: categories.filter((item) => item !== name) })}>×</button>
            </span>
          )) || <span className="muted">No categories yet</span>}
        </div>
      </div>
      <div className="card" style={{ marginBottom: 16 }}>
        <h2 className="section-title" style={{ margin: "0 0 4px" }}>Subcategories</h2>
        <p className="muted" style={{ margin: "0 0 12px" }}>Each category can have its own set of subcategories.</p>
        <div className="filters" style={{ marginBottom: 12 }}>
          <select value={activeCat} onChange={(e) => setSubCat(e.target.value)} style={{ minWidth: 180 }}>{categories.map((name) => <option key={name}>{name}</option>)}</select>
          <input value={newSub} onChange={(e) => setNewSub(e.target.value)} placeholder="New subcategory name" style={{ flex: 1 }} />
          <button className="btn btn-primary" onClick={() => { const v = newSub.trim(); if (!v || !activeCat) return; save({ subcategories: { ...(settings.subcategories || {}), [activeCat]: [...subs, v] } }); setNewSub(""); }}>+ Add</button>
        </div>
        <div className="chip-row">
          {subs.map((name) => (
            <span className="chip" key={name}>{name}
              <button title="Rename" onClick={() => { const next = (prompt("Rename subcategory", name) || "").trim(); if (!next || next === name) return; save({ subcategories: { ...(settings.subcategories || {}), [activeCat]: subs.map((item) => item === name ? next : item) } }); }}>✎</button>
              <button title="Remove" onClick={() => save({ subcategories: { ...(settings.subcategories || {}), [activeCat]: subs.filter((item) => item !== name) } })}>×</button>
            </span>
          )) || <span className="muted">No subcategories under {activeCat} yet</span>}
        </div>
      </div>
      <div className="card">
        <h2 className="section-title" style={{ margin: "0 0 4px" }}>Payment modes</h2>
        <p className="muted" style={{ margin: "0 0 12px" }}>Used on the Expense form and the payment-mode breakdown on the dashboard.</p>
        <div className="filters" style={{ marginBottom: 12 }}>
          <input value={newMode} onChange={(e) => setNewMode(e.target.value)} placeholder="New payment mode (e.g. UPI, Amazon Pay)" style={{ flex: 1 }} />
          <button className="btn btn-primary" onClick={() => { const v = newMode.trim(); if (!v) return; save({ paymentModes: [...(settings.paymentModes || []), v] }); setNewMode(""); }}>+ Add</button>
        </div>
        <div className="chip-row">
          {(settings?.paymentModes || []).map((name) => (
            <span className="chip" key={name}>{name}
              <button title="Rename" onClick={() => { const next = (prompt("Rename payment mode", name) || "").trim(); if (!next || next === name) return; save({ paymentModes: (settings.paymentModes || []).map((item) => item === name ? next : item) }); }}>✎</button>
              <button title="Remove" onClick={() => save({ paymentModes: (settings.paymentModes || []).filter((item) => item !== name) })}>×</button>
            </span>
          )) || <span className="muted">No payment modes yet</span>}
        </div>
      </div>
    </section>
  );
}

function renameKey(map, from, to) {
  const next = { ...(map || {}) };
  if (next[from] && !next[to]) next[to] = next[from];
  delete next[from];
  return next;
}

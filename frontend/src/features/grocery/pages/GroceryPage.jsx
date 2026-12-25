import { useEffect, useMemo, useState } from "react";
import EnvBadge from "../../../EnvBadge";
import { groceryApi } from "../api/groceryApi";
import ErrorBanner from "../components/ErrorBanner";
import PriceChart, { colorFor } from "../components/PriceChart";
import "../grocery.css";

const UNITS = ["kg", "g", "L", "ml", "pcs", "pack", "bunch", "dozen"];
const PAGES = {
  add: ["Add purchase", "Log the price each time you buy something. Saved for the signed-in person."],
  all: ["All items", "Compare how every item’s price moved over time."],
  item: ["By item", "Pick one grocery and see its price history."],
  date: ["By date", "Pick a day to see what you bought and how each item’s price has changed."],
  fix: ["Correction", "Items that look like the same thing under different names. Rename the wrong one, or mark them as fine."],
};

function money(n) {
  return "₹" + Number(n).toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}
function niceDate(s) {
  return new Date(s + "T00:00:00").toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });
}
function today() {
  return new Date().toISOString().slice(0, 10);
}

export default function GroceryPage({ env }) {
  const [view, setView] = useState("add");
  const [menuOpen, setMenuOpen] = useState(false);
  const [dark, setDark] = useState(localStorage.getItem("grocery-theme") === "dark");
  const [clock, setClock] = useState(new Date());
  const [error, setError] = useState("");
  const [loaded, setLoaded] = useState(false);
  const [toast, setToast] = useState("");
  const [list, setList] = useState({ purchases: [], dates: [], purchaseCount: 0, itemCount: 0, totalSpent: 0, empty: true });
  const [addDate, setAddDate] = useState("all");
  const [itemNames, setItemNames] = useState([]);
  const [itemName, setItemName] = useState("");
  const [history, setHistory] = useState(null);
  const [dates, setDates] = useState(null);
  const [datePick, setDatePick] = useState("all");
  const [dateDetail, setDateDetail] = useState(null);
  const [dateItem, setDateItem] = useState("all");
  const [dateChange, setDateChange] = useState("all");
  const [dateMetric, setDateMetric] = useState("both");
  const [corrections, setCorrections] = useState({ open: [], dismissed: 0 });
  const [hidden, setHidden] = useState(new Set());
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({ item: "", price: "", qty: "1", unit: "kg", date: today(), store: "" });

  const canSave = loaded && !error;

  function showToast(msg) {
    setToast(msg);
    setTimeout(() => setToast(""), 1800);
  }

  async function loadView(next = view, date = addDate) {
    setError("");
    try {
      if (next === "add") {
        const data = await groceryApi.purchases(date);
        setList(data);
      } else {
        const data = await groceryApi.purchases();
        setList(data);
      }
      const names = await groceryApi.items();
      setItemNames(names);
      if (next === "item") {
        const chosen = itemName && names.includes(itemName) ? itemName : names[0] || "";
        setItemName(chosen);
        setHistory(chosen ? await groceryApi.history(chosen) : null);
      }
      if (next === "all") {
        setHidden(new Set(names.map((n) => n.toLowerCase())));
      }
      if (next === "date") {
        const totals = await groceryApi.dates();
        setDates(totals);
        const chosen = datePick !== "all" && totals.dates.includes(datePick) ? datePick : (totals.dates[0] || "all");
        setDatePick(chosen);
        setDateDetail(chosen !== "all" ? await groceryApi.dateDetail(chosen) : null);
      }
      if (next === "fix") {
        setCorrections(await groceryApi.corrections());
      }
      setLoaded(true);
    } catch (err) {
      if (err.status === 401) {
        window.location.href = "/login";
        return;
      }
      setLoaded(false);
      setError(err.message || "Could not load grocery data");
    }
  }

  useEffect(() => {
    document.documentElement.setAttribute("data-theme", dark ? "dark" : "light");
    localStorage.setItem("grocery-theme", dark ? "dark" : "light");
  }, [dark]);

  useEffect(() => {
    const id = setInterval(() => setClock(new Date()), 1000);
    return () => clearInterval(id);
  }, []);

  useEffect(() => {
    loadView("add", "all");
  }, []);

  const names = itemNames;
  const purchases = list.purchases || [];

  async function savePurchase(event) {
    event.preventDefault();
    if (!canSave) return;
    try {
      const payload = { ...form, price: Number(form.price), qty: Number(form.qty) };
      if (modal?.id) await groceryApi.update(modal.id, payload);
      else await groceryApi.create(payload);
      setModal(null);
      showToast(modal?.id ? "Updated" : "Saved");
      await loadView(view, addDate);
    } catch (err) {
      showToast(err.message || "Could not save");
    }
  }

  async function remove(id) {
    if (!canSave) return;
    try {
      await groceryApi.remove(id);
      showToast("Deleted");
      await loadView(view, addDate);
    } catch (err) {
      showToast(err.message || "Could not delete");
    }
  }

  function openModal(existing) {
    if (!canSave) return;
    setForm(existing ? {
      item: existing.item,
      price: existing.price,
      qty: existing.qty,
      unit: UNITS.includes(existing.unit) ? existing.unit : existing.unit,
      date: String(existing.date).slice(0, 10),
      store: existing.store || "",
    } : { item: "", price: "", qty: "1", unit: "kg", date: today(), store: "" });
    setModal(existing || { id: null });
  }

  const allSeries = useMemo(() => names
    .filter((n) => !hidden.has(n.toLowerCase()))
    .map((n) => ({
      name: n,
      color: colorFor(n, names),
      points: purchases.filter((p) => p.item === n).slice().reverse().map((p) => ({ date: String(p.date).slice(0, 10), price: p.price })),
    })), [names, hidden, purchases]);

  return (
    <div className="grocery-app">
      <div className="grocery-env"><EnvBadge env={env} /></div>
      <button className="menu-toggle" aria-label="Menu" onClick={() => setMenuOpen(true)}>
        <svg width="22" height="22" fill="none" stroke="currentColor" strokeWidth="2"><path d="M4 7h14M4 12h14M4 17h14" /></svg>
      </button>
      <div className={`overlay ${menuOpen ? "show" : ""}`} onClick={() => setMenuOpen(false)} />
      <aside className={`sidebar ${menuOpen ? "open" : ""}`}>
        <div className="brand">
          <div className="brand-icon">🛒</div>
          <div>
            <div className="brand-title">Grocery Tracker</div>
            <div className="brand-sub">Price history</div>
          </div>
        </div>
        <div className="sidebar-date">{clock.toLocaleDateString("en-IN", { weekday: "short", day: "numeric", month: "short" })}</div>
        <div className="sidebar-clock">{clock.toLocaleTimeString("en-IN", { hour: "2-digit", minute: "2-digit", second: "2-digit" })}</div>
        <nav className="nav">
          {Object.keys(PAGES).map((id) => (
            <button key={id} className={`nav-item ${view === id ? "active" : ""}`} onClick={() => { setView(id); setMenuOpen(false); loadView(id, addDate); }}>
              {PAGES[id][0]}
              {id === "fix" && corrections.open.length > 0 && <span className="nav-badge">{corrections.open.length}</span>}
            </button>
          ))}
        </nav>
        <div className="sidebar-footer">
          <button className="side-btn" onClick={() => { window.location.href = "/"; }}>Back to Vickyshub</button>
          <button className="side-btn" onClick={() => setDark((v) => !v)}>{dark ? "Light mode" : "Dark mode"}</button>
          {list.empty && (
            <button className="side-btn" onClick={() => document.getElementById("backupFile").click()}>Load old backup</button>
          )}
        </div>
      </aside>
      <main className="main">
        <div className="page-head">
          <div>
            <h1>{PAGES[view][0]}</h1>
            <p className="sub">{PAGES[view][1]}</p>
          </div>
          <div className="head-actions">
            {view === "add" && <button className="btn btn-g import-bill" type="button" onClick={() => document.getElementById("billFile").click()}>Import bill (JSON)</button>}
            {view === "add" && <button className="plus-btn" title="Add purchase" onClick={() => openModal()}>+</button>}
          </div>
        </div>
        <ErrorBanner message={error} />
        {error && <p className="hint">Grocery data did not load. Saving is turned off until a successful reload.</p>}

        {view === "add" && (
          <section>
            <div className="grid-3">
              <div className="card stat"><div className="lbl">Purchases</div><div className="val">{list.purchaseCount}</div></div>
              <div className="card stat"><div className="lbl">Items</div><div className="val">{list.itemCount}</div></div>
              <div className="card stat"><div className="lbl">Total spent</div><div className="val">{money(list.totalSpent || 0)}</div></div>
            </div>
            <div className="card" style={{ marginTop: 16 }}>
              <div className="card-h date-head">
                <span>Purchases</span>
                <select value={addDate} onChange={(e) => { setAddDate(e.target.value); loadView("add", e.target.value); }} style={{ width: "auto", minWidth: 170 }}>
                  <option value="all">All dates</option>
                  {(list.dates || []).map((d) => <option key={d} value={d}>{niceDate(d)}</option>)}
                </select>
              </div>
              <div className="card-b">
                <PurchaseTable rows={purchases} withItem onEdit={openModal} onDelete={remove} disabled={!canSave} />
              </div>
            </div>
          </section>
        )}

        {view === "all" && (
          <div className="card">
            <div className="card-h">Prices by date — all items</div>
            <div className="card-b">
              <div className="legend">
                {names.map((n) => (
                  <button key={n} type="button" className={hidden.has(n.toLowerCase()) ? "off" : ""} onClick={() => {
                    const next = new Set(hidden);
                    const key = n.toLowerCase();
                    if (next.has(key)) next.delete(key); else next.add(key);
                    setHidden(next);
                  }}>
                    <span className="swatch" style={{ background: colorFor(n, names) }} />{n}
                  </button>
                ))}
              </div>
              {allSeries.length ? <PriceChart series={allSeries} /> : <p className="empty">Click item names above to show their prices.</p>}
            </div>
          </div>
        )}

        {view === "item" && (
          <section>
            <div className="toolbar" style={{ marginBottom: 14 }}>
              <label style={{ margin: "0 8px 0 0" }}>Item</label>
              <select value={itemName} onChange={async (e) => {
                setItemName(e.target.value);
                try { setHistory(e.target.value ? await groceryApi.history(e.target.value) : null); }
                catch (err) { setError(err.message); setLoaded(false); }
              }} style={{ maxWidth: 320 }}>
                {names.length ? names.map((n) => <option key={n}>{n}</option>) : <option value="">No items yet</option>}
              </select>
            </div>
            <div className="grid-3">
              <div className="card stat"><div className="lbl">Last price</div><div className="val">{history ? money(history.lastPrice) : "—"}</div><div className="mini">{history?.changeLabel}</div></div>
              <div className="card stat"><div className="lbl">Lowest</div><div className="val">{history ? money(history.lowest) : "—"}</div><div className="mini">{history ? `${history.buyCount} buys` : ""}</div></div>
              <div className="card stat"><div className="lbl">Highest</div><div className="val">{history ? money(history.highest) : "—"}</div><div className="mini">{history ? `avg ${money(history.average)}` : ""}</div></div>
            </div>
            <div className="grid-2" style={{ marginTop: 16 }}>
              <div className="card stat"><div className="lbl">Lowest per unit</div><div className="val">{history?.lowestPerUnit != null ? money(history.lowestPerUnit) : "—"}</div><div className="mini">{history?.perUnitLabel}</div></div>
              <div className="card stat"><div className="lbl">Highest per unit</div><div className="val">{history?.highestPerUnit != null ? money(history.highestPerUnit) : "—"}</div><div className="mini">{history?.perUnitLabel}</div></div>
            </div>
            <div className="card" style={{ marginTop: 16 }}>
              <div className="card-h">Price history</div>
              <div className="card-b">
                <PriceChart series={history ? [{ name: history.name, color: colorFor(history.name, names), points: history.purchases.map((p) => ({ date: String(p.date).slice(0, 10), price: p.price })) }] : []} />
              </div>
            </div>
            <div className="card" style={{ marginTop: 16 }}>
              <div className="card-h">Price per 1 {history?.perUnitComparable ? history.purchases[0]?.comparableUnit : "unit"}</div>
              <div className="card-b">
                {history?.perUnitComparable
                  ? <PriceChart series={[{ name: history.name, color: colorFor(history.name, names), points: history.purchases.map((p) => ({ date: String(p.date).slice(0, 10), price: p.comparablePerUnit })) }]} />
                  : <p className="empty">{history?.perUnitLabel || "Add a purchase first."}</p>}
              </div>
            </div>
            <div className="card" style={{ marginTop: 16 }}>
              <div className="card-h">Purchases</div>
              <div className="card-b"><PurchaseTable rows={history ? [...history.purchases].reverse() : []} onEdit={openModal} onDelete={remove} disabled={!canSave} /></div>
            </div>
          </section>
        )}

        {view === "date" && dates && (
          <section>
            <div className="toolbar" style={{ marginBottom: 14 }}>
              <label style={{ margin: "0 8px 0 0" }}>Date</label>
              <select value={datePick} onChange={async (e) => {
                const value = e.target.value;
                setDatePick(value);
                setDateItem("all");
                setDateChange("all");
                try { setDateDetail(value === "all" ? null : await groceryApi.dateDetail(value)); }
                catch (err) { setError(err.message); setLoaded(false); }
              }}>
                <option value="all">All dates</option>
                {dates.dates.map((d) => <option key={d} value={d}>{niceDate(d)}</option>)}
              </select>
              <label style={{ margin: "0 8px 0 14px" }}>Item</label>
              <select value={dateItem} disabled={datePick === "all"} onChange={(e) => setDateItem(e.target.value)}>
                <option value="all">{datePick === "all" ? "Pick a date first" : "All items"}</option>
                {(dateDetail?.items || []).map((item) => <option key={item.name}>{item.name}</option>)}
              </select>
              <label style={{ margin: "0 8px 0 14px" }}>Price</label>
              <select value={dateChange} disabled={datePick === "all"} onChange={(e) => { setDateChange(e.target.value); setDateItem("all"); }}>
                <option value="all">All</option>
                <option value="up">Price hiked</option>
                <option value="down">Price reduced</option>
                <option value="same">Same price</option>
                <option value="new">First time bought</option>
              </select>
              <span className="lbl-inline" style={{ margin: "0 8px 0 14px" }}>Graph</span>
              <div className="seg">
                {["price", "unit", "both"].map((metric) => (
                  <button key={metric} type="button" className={dateMetric === metric ? "on" : ""} onClick={() => setDateMetric(metric)}>
                    {metric === "price" ? "Total price" : metric === "unit" ? "Per 1 unit" : "Both"}
                  </button>
                ))}
              </div>
            </div>
            <div className="grid-3">
              <div className="card stat"><div className="lbl">Shopping days</div><div className="val">{datePick === "all" ? dates.shoppingDays : 1}</div></div>
              <div className="card stat"><div className="lbl">Total spent</div><div className="val">{money(datePick === "all" ? dates.totalSpent : (dates.totals.find((row) => row.date === datePick)?.total || 0))}</div></div>
              <div className="card stat"><div className="lbl">Items bought</div><div className="val">{datePick === "all" ? dates.purchaseCount : (dateDetail?.items.length || 0)}</div></div>
            </div>
            <div className="card" style={{ marginTop: 16 }}>
              <div className="card-h">Total spent per date</div>
              <div className="card-b">
                {(datePick === "all" ? dates.totals : dates.totals.filter((row) => row.date === datePick)).map((row) => (
                  <div className="bar-row" key={row.date}>
                    <div className="bar-label">{niceDate(row.date)}</div>
                    <div className="bar-track"><div className="bar-fill" style={{ width: `${(Number(row.total) / Math.max(...dates.totals.map((x) => Number(x.total)), 1)) * 100}%`, background: "var(--accent)" }} /></div>
                    <div className="bar-val">{money(row.total)}</div>
                  </div>
                ))}
              </div>
            </div>
            {datePick === "all" && <p className="hint">Pick a date above to see the items you bought that day and each item’s price history.</p>}
            {(dateDetail?.items || [])
              .filter((item) => dateChange === "all" || item.status === dateChange)
              .filter((item) => dateItem === "all" || item.name === dateItem)
              .map((item) => (
                <div className="card" style={{ marginTop: 16 }} key={item.name}>
                  <div className="card-h date-head">
                    <span>{item.name} <small style={{ color: "var(--muted)", fontWeight: 400 }}>· bought {item.qtyLabel} · {item.purchaseCount} purchases so far</small></span>
                    <span className="tot">{money(item.lastPrice)} · {money(item.perUnit)} / {item.unit}</span>
                  </div>
                  <div className="card-b">
                    <div className={dateMetric === "both" ? "two-up" : ""}>
                      {dateMetric !== "unit" && (
                        <div>
                          <div className="lbl">TOTAL PRICE</div>
                          <PriceChart minW={dateMetric === "both" ? 380 : 760} series={[{ name: item.name, color: colorFor(item.name, names), points: item.history.map((p) => ({ date: String(p.date).slice(0, 10), price: p.price, hl: String(p.date).slice(0, 10) === datePick })) }]} />
                          <p className="hint">{item.totalChange}</p>
                        </div>
                      )}
                      {dateMetric !== "price" && (
                        <div>
                          <div className="lbl">PRICE PER 1 UNIT</div>
                          <PriceChart minW={dateMetric === "both" ? 380 : 760} series={[{ name: item.name, color: colorFor(item.name, names), points: item.history.map((p) => ({ date: String(p.date).slice(0, 10), price: p.comparablePerUnit, hl: String(p.date).slice(0, 10) === datePick })) }]} />
                          <p className="hint">{item.unitChange}</p>
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              ))}
          </section>
        )}

        {view === "fix" && (
          <section>
            <div className="card stat" style={{ marginBottom: 16 }}>
              <div style={{ display: "flex", justifyContent: "space-between", gap: 12, flexWrap: "wrap" }}>
                <div className="lbl">Needs a look</div>
                <button type="button" className="btn btn-g" onClick={() => loadView("fix")}>↻ Run correction again</button>
              </div>
              <div className="val">{corrections.open.length} group{corrections.open.length === 1 ? "" : "s"}</div>
              <div className="mini">
                Press Edit on the entry with the wrong name and rename it there.
                {corrections.dismissed > 0 && <> · {corrections.dismissed} pair{corrections.dismissed === 1 ? "" : "s"} marked OK <button type="button" className="btn btn-g" onClick={async () => { await groceryApi.clearOk(); loadView("fix"); }}>Show them again</button></>}
              </div>
            </div>
            {!corrections.open.length && <div className="card"><p className="empty">No similar-looking names right now.</p></div>}
            {corrections.open.map((group, gi) => (
              <div className="card" style={{ marginBottom: 16 }} key={gi}>
                <div className="card-h">Possible duplicates · {group.names.length} names</div>
                <div className="card-b">
                  {group.names.map((info) => (
                    <div key={info.name} style={{ padding: "8px 0 4px" }}>
                      <div style={{ fontWeight: 700 }}>{info.name} <span className="meta" style={{ fontWeight: 400 }}>· {info.count} purchase{info.count === 1 ? "" : "s"}</span></div>
                      {info.purchases.map((p) => (
                        <div className="fix-var" key={p.id}>
                          <span className="meta" style={{ minWidth: 110 }}>{niceDate(String(p.date).slice(0, 10))}</span>
                          <span className="meta" style={{ flex: 1 }}>{money(p.price)} for {p.qty} {p.unit}{p.store ? ` · ${p.store}` : ""}</span>
                          <button type="button" className="btn btn-g" disabled={!canSave} onClick={() => openModal(p)}>Edit</button>
                        </div>
                      ))}
                    </div>
                  ))}
                  <div className="fix-actions">
                    <button type="button" className="btn btn-g" disabled={!canSave} onClick={async () => {
                      await groceryApi.markOk(group.names.map((row) => row.name));
                      showToast("Marked OK — keeping them separate");
                      loadView("fix");
                    }}>It’s OK — keep them separate</button>
                  </div>
                </div>
              </div>
            ))}
          </section>
        )}
      </main>

      {modal && (
        <div className="modal-back show" onClick={(e) => { if (e.target === e.currentTarget) setModal(null); }}>
          <div className="modal">
            <div className="modal-h">
              <span>{modal.id ? "Edit purchase" : "Add purchase"}</span>
              <button className="modal-x" type="button" onClick={() => setModal(null)}>×</button>
            </div>
            <div className="modal-b">
              <form className="form" onSubmit={savePurchase}>
                <div className="full">
                  <label>Item</label>
                  <input list="itemNames" value={form.item} onChange={(e) => setForm({ ...form, item: e.target.value })} required />
                  <datalist id="itemNames">{names.map((n) => <option key={n} value={n} />)}</datalist>
                </div>
                <div><label>Price (₹)</label><input type="number" min="0" step="0.01" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} required /></div>
                <div><label>Date</label><input type="date" value={form.date} onChange={(e) => setForm({ ...form, date: e.target.value })} required /></div>
                <div><label>Quantity</label><input type="number" min="0" step="0.01" value={form.qty} onChange={(e) => setForm({ ...form, qty: e.target.value })} required /></div>
                <div>
                  <label>Unit</label>
                  <select value={form.unit} onChange={(e) => setForm({ ...form, unit: e.target.value })}>
                    {UNITS.map((unit) => <option key={unit}>{unit}</option>)}
                  </select>
                </div>
                <div className="full"><div className="qty-preview">{form.qty || 1} {form.unit}</div></div>
                <div className="full"><label>Store (optional)</label><input value={form.store} onChange={(e) => setForm({ ...form, store: e.target.value })} /></div>
                <div className="full btn-row">
                  <button className="btn btn-g" type="button" onClick={() => setModal(null)}>Cancel</button>
                  <button className="btn btn-p" type="submit" disabled={!canSave}>Save</button>
                </div>
              </form>
              <p className="hint">Same item name each time so graphs can compare. Price is the total paid for that quantity.</p>
            </div>
          </div>
        </div>
      )}

      <div className={`toast ${toast ? "show" : ""}`}>{toast}</div>
      <input id="billFile" type="file" accept="application/json" hidden onChange={async (e) => {
        const file = e.target.files[0];
        e.target.value = "";
        if (!file || !canSave) return;
        try {
          const data = JSON.parse(await file.text());
          const rows = Array.isArray(data) ? data : data.purchases;
          const result = await groceryApi.importBill(rows);
          showToast(`Added ${result.added}${result.skipped ? `, skipped ${result.skipped} duplicates` : ""}${result.invalid ? `, ${result.invalid} invalid` : ""}`);
          await loadView(view, addDate);
        } catch (err) {
          showToast(err.message || "Could not import that file");
        }
      }} />
      <input id="backupFile" type="file" accept="application/json" hidden onChange={async (e) => {
        const file = e.target.files[0];
        e.target.value = "";
        if (!file || !canSave) return;
        try {
          const data = JSON.parse(await file.text());
          const purchases = Array.isArray(data) ? data : data.purchases;
          await groceryApi.backup({ purchases, okPairs: data.okPairs || [] });
          showToast("Old backup loaded");
          await loadView(view, addDate);
        } catch (err) {
          showToast(err.message || "Could not load that backup");
        }
      }} />
    </div>
  );
}

function PurchaseTable({ rows, withItem, onEdit, onDelete, disabled }) {
  if (!rows.length) return <p className="empty">No purchases yet.</p>;
  return (
    <table className="data">
      <thead>
        <tr>
          {withItem && <th>Item</th>}
          <th>Date</th>
          <th>Qty</th>
          <th className="num">Price</th>
          <th className="num">Per unit</th>
          <th>Store</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        {rows.map((p) => (
          <tr key={p.id}>
            {withItem && <td>{p.item}</td>}
            <td>{niceDate(String(p.date).slice(0, 10))}</td>
            <td>{p.qty} {p.unit}</td>
            <td className="num">{money(p.price)}</td>
            <td className="num">{money(p.perUnit)} / {p.unit}</td>
            <td>{p.store}</td>
            <td>
              <button type="button" className="btn btn-g" disabled={disabled} onClick={() => onEdit(p)}>Edit</button>{" "}
              <button type="button" className="btn btn-d" disabled={disabled} onClick={() => onDelete(p.id)}>Delete</button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

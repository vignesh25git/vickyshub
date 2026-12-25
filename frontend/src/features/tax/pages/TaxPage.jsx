import { useEffect, useRef, useState } from "react";
import EnvBadge from "../../../EnvBadge";
import { taxApi } from "../api/taxApi";
import TaxCompView from "../components/TaxCompView";
import TaxDedView from "../components/TaxDedView";
import TaxDefView from "../components/TaxDefView";
import TaxDetailsView from "../components/TaxDetailsView";
import TaxEarnView from "../components/TaxEarnView";
import TaxHowModal from "../components/TaxHowModal";
import { TaxAdvanceView, TaxInvestView, TaxOtherView, TaxStocksView } from "../components/TaxMoneyViews";
import { TaxColsModal, TaxHeader } from "../components/TaxModals";
import TaxPropsView, { TaxPropModal } from "../components/TaxPropsView";
import { TaxFilingModal, TaxFilingView, TaxSlabsView, TaxTakeHomeView } from "../components/TaxRestViews";
import TaxSidebar from "../components/TaxSidebar";
import { VIEWS } from "../taxFormat";
import { changeDef, extraYearRule, nextFyKey, saveDraft } from "../taxActions";
import "../tax.css";

export default function TaxPage({ env }) {
  const backupRef = useRef(null);
  const [view, setView] = useState("tax");
  const [menuOpen, setMenuOpen] = useState(false);
  const [theme, setTheme] = useState(() => localStorage.getItem("tax-theme") === "dark" ? "dark" : "light");
  const [error, setError] = useState("");
  const [loaded, setLoaded] = useState(false);
  const [toast, setToast] = useState("");
  const [clock, setClock] = useState({ date: "", time: "" });
  const [board, setBoard] = useState(null);
  const [fy, setFy] = useState("2026-27");
  const [taxTab, setTaxTab] = useState("add");
  const [dedTab, setDedTab] = useState("c80");
  const [how, setHow] = useState(null);
  const [filingKind, setFilingKind] = useState(null);
  const [colsOpen, setColsOpen] = useState(false);
  const [propDraft, setPropDraft] = useState(null);
  const [sell, setSell] = useState(null);
  const [inv, setInv] = useState({ type: "share", name: "", date: "", qty: "", price: "", charges: "", fmv: "" });
  const [slabsEditing, setSlabsEditing] = useState(false);
  const meta = VIEWS.find((row) => row[0] === view) || VIEWS[0];
  const year = board?.year || {};

  function showToast(message) { setToast(message); setTimeout(() => setToast(""), 2200); }

  async function reload(nextFy = fy, takeHomeMonth) {
    const next = await taxApi.board({ fy: nextFy, takeHomeMonth });
    setBoard(next); setFy(next.fy); setLoaded(true); setError("");
    return next;
  }

  useEffect(() => {
    const tick = () => {
      const now = new Date();
      setClock({
        date: now.toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long", year: "numeric" }),
        time: now.toLocaleTimeString("en-IN", { hour: "2-digit", minute: "2-digit", second: "2-digit" }),
      });
    };
    tick();
    const id = setInterval(tick, 1000);
    reload().catch((err) => { setLoaded(false); setError((err.message || "Could not load tax data") + " Saving is turned off until a successful reload."); });
    return () => clearInterval(id);
  }, []);

  async function saveIfReady(work) {
    if (!loaded) { showToast("Tax data did not load. Saving is turned off."); return; }
    try { await work(); await reload(fy); } catch (err) { showToast(err.message || "Could not save"); }
  }

  function patchYear(patch) { return saveIfReady(() => saveDraft(board, (_d, y) => Object.assign(y, patch))); }

  return (
    <div className="tax-app" data-theme={theme}>
      <div className="tax-env"><EnvBadge env={env} /></div>
      <TaxSidebar view={view} clock={clock} theme={theme} empty={board?.empty} menuOpen={menuOpen}
        onView={(next, toggle) => { if (toggle) { setMenuOpen((open) => !open); return; } setView(next); setMenuOpen(false); }}
        onTheme={() => { const next = theme === "dark" ? "light" : "dark"; localStorage.setItem("tax-theme", next); setTheme(next); }}
        onBackup={() => backupRef.current?.click()} />
      {menuOpen ? <div className="overlay show" onClick={() => setMenuOpen(false)} /> : null}
      <main className="main">
        {error ? <div style={{ margin: "0 0 16px", padding: "12px 14px", borderRadius: 10, background: "#fde8e8", color: "#9b1c1c" }}>{error}</div> : null}
        <TaxHeader board={board} fy={fy} viewTitle={meta[1]} viewSub={meta[2]}
          onFy={(next) => saveIfReady(async () => { await taxApi.saveSettings({ fy: next }); setFy(next); })}
          onRegime={(regime) => patchYear({ regime })} />
        {board && view === "tax" ? <TaxDetailsView board={board} taxTab={taxTab} onTab={setTaxTab} /> : null}
        {board && view === "comp" ? <TaxCompView board={board} onHow={setHow} /> : null}
        {board && view === "define" ? <TaxDefView board={board} year={year} canCopy={!!board.prevFy}
          onDef={(key, side, value) => saveIfReady(() => changeDef(board, key, side, value))}
          onFood={(checked) => patchYear({ foodAddToGross: checked })}
          onApply={() => saveIfReady(async () => { await taxApi.applyDefinition(fy); showToast("Updated months that have no TDS yet"); })}
          onCopy={() => saveIfReady(async () => {
            const src = board.document.years?.[board.prevFy];
            if (!src?.def) { showToast("Previous year has no definition saved yet"); return; }
            await saveDraft(board, (_d, y) => { y.def = JSON.parse(JSON.stringify(src.def)); y.foodAddToGross = !!src.foodAddToGross; });
            await taxApi.applyDefinition(fy);
            showToast("Definition copied from " + board.prevFy + " — months without TDS updated");
          })} /> : null}
        {board && view === "earnings" ? <TaxEarnView board={board} year={year} onCols={() => setColsOpen(true)}
          onMonth={(index, key, value) => saveIfReady(() => saveDraft(board, (_d, y) => { y.months[index] = { ...y.months[index], [key]: Number(value) || 0 }; }))} /> : null}
        {board && view === "deductions" ? <TaxDedView board={board} year={year} tab={dedTab} onTab={setDedTab}
          onDed={(section, key, field, value) => saveIfReady(() => saveDraft(board, (_d, y) => { y[section] = y[section] || {}; y[section][key] = { ...(y[section][key] || { a: 0, d: 0, pe: 0 }), [field]: Number(value) || 0 }; }))}
          onExtra={(key, value) => saveIfReady(() => saveDraft(board, (_d, y) => { y.extra = { ...y.extra, [key]: Number(value) || 0 }; }))}
          onYear={(key, value) => patchYear({ [key]: value })} /> : null}
        {board && view === "rent" ? <TaxPropsView board={board}
          onAdd={() => setPropDraft({ mode: "edit", property: { name: "", type: "let", rent: 0, muni: 0, hasLoan: false, interest: 0, principal: 0, inCalc: true }, netOld: 0 })}
          onCopy={() => saveIfReady(() => saveDraft(board, (_d, y) => {
            const src = board.document.years?.[board.copyPropsFrom]?.props || [];
            y.props = src.map((row) => ({ ...row, id: null })); y.propsSeeded = true;
            showToast("Copied " + src.length + " propert" + (src.length === 1 ? "y" : "ies") + " from " + board.copyPropsFrom);
          }))}
          onToggle={(property, checked) => saveIfReady(() => taxApi.updateProperty(property.id, { ...property, inCalc: checked }))}
          onView={(row) => setPropDraft({ mode: "view", property: { ...row.property }, netOld: row.netOld })}
          onEdit={(row) => setPropDraft({ mode: "edit", property: { ...row.property }, netOld: row.netOld })}
          onDelete={(property) => { if (!window.confirm("Remove this property from " + fy + "?")) return; saveIfReady(() => taxApi.deleteProperty(property.id)); }} /> : null}
        {board && view === "advance" ? <TaxAdvanceView year={year} total={board.advanceTotal}
          onChange={(index, field, value) => saveIfReady(() => saveDraft(board, (_d, y) => { y.advance[index] = { ...y.advance[index], [field]: field === "amount" ? Number(value) || 0 : value }; }))}
          onAdd={() => saveIfReady(() => saveDraft(board, (_d, y) => { y.advance = [...(y.advance || []), { due: "Extra", amount: 0, note: "" }]; }))}
          onDelete={(index) => saveIfReady(() => saveDraft(board, (_d, y) => { y.advance = y.advance.filter((_, i) => i !== index); }))} /> : null}
        {board && view === "invest" ? <TaxInvestView board={board} form={inv} sell={sell} onForm={setInv}
          onAdd={() => saveIfReady(async () => {
            if (!inv.name.trim() || !inv.date || !Number(inv.qty) || !Number(inv.price)) { showToast("Enter name, date, quantity and price"); return; }
            await taxApi.createHolding({ id: Date.now().toString(36), type: inv.type, name: inv.name.trim(), date: inv.date, qty: Number(inv.qty), price: Number(inv.price), charges: Number(inv.charges) || 0, fmv: Number(inv.fmv) || 0 });
            setInv({ type: inv.type, name: "", date: "", qty: "", price: "", charges: "", fmv: "" });
          })}
          onSell={(group) => setSell({ key: group.key, name: group.name, date: "", qty: "", price: "", charges: "" })}
          onSellForm={setSell} onSellCancel={() => setSell(null)}
          onSellSave={() => saveIfReady(async () => { await taxApi.sell({ key: sell.key, date: sell.date, qty: Number(sell.qty), price: Number(sell.price), charges: Number(sell.charges) || 0 }); setSell(null); showToast("Sale added to Stocks & gains"); })}
          onRemove={(holding) => { if (!window.confirm("Remove this purchase?")) return; saveIfReady(() => taxApi.deleteHolding(holding.id)); }} /> : null}
        {board && view === "stocks" ? <TaxStocksView board={board} year={year}
          onSale={(index, field, value) => saveIfReady(() => saveDraft(board, (_d, y) => { y.sales[index] = { ...y.sales[index], [field]: field === "date" || field === "name" || field === "kind" ? value : Number(value) || 0 }; }))}
          onDiv={(index, field, value) => saveIfReady(() => saveDraft(board, (_d, y) => { y.dividends[index] = { ...y.dividends[index], [field]: field === "amount" ? Number(value) || 0 : value }; }))}
          onAddSale={() => saveIfReady(() => saveDraft(board, (_d, y) => { y.sales = [...(y.sales || []), { date: "", name: "", qty: 0, sale: 0, cost: 0, kind: "eq-st" }]; }))}
          onAddDiv={() => saveIfReady(() => saveDraft(board, (_d, y) => { y.dividends = [...(y.dividends || []), { source: "", amount: 0 }]; }))}
          onDelSale={(index) => saveIfReady(() => saveDraft(board, (_d, y) => { y.sales = y.sales.filter((_, i) => i !== index); }))}
          onDelDiv={(index) => saveIfReady(() => saveDraft(board, (_d, y) => { y.dividends = y.dividends.filter((_, i) => i !== index); }))} /> : null}
        {board && view === "other" ? <TaxOtherView year={year} total={board.otherTotal}
          onChange={(index, field, value) => saveIfReady(() => saveDraft(board, (_d, y) => { y.otherIncome[index] = { ...y.otherIncome[index], [field]: field === "amount" ? Number(value) || 0 : value }; }))}
          onAdd={() => saveIfReady(() => saveDraft(board, (_d, y) => { y.otherIncome = [...(y.otherIncome || []), { name: "Other", amount: 0, tta: false }]; }))}
          onDelete={(index) => saveIfReady(() => saveDraft(board, (_d, y) => { y.otherIncome = y.otherIncome.filter((_, i) => i !== index); }))} /> : null}
        {board && view === "filing" ? <TaxFilingView board={board} onViewTax={setFilingKind} /> : null}
        {board && view === "takehome" ? <TaxTakeHomeView board={board} year={year}
          onMonth={(index) => saveIfReady(async () => { await saveDraft(board, (_d, y) => { y.takeHomeMonth = index; }); await reload(fy, index); })}
          onPt={(checked) => saveIfReady(async () => { await saveDraft(board, (_d, y) => { y.ptDeduct = checked; }); showToast(checked ? "Profession tax reduced from taxable income" : "Profession tax NOT reduced from taxable income"); })} /> : null}
        {board && view === "slabs" ? <TaxSlabsView board={board} editing={slabsEditing} onEdit={() => setSlabsEditing((on) => !on)}
          onAddYear={() => saveIfReady(async () => { const next = nextFyKey(board.yearLabels); await taxApi.saveRule(next.key, extraYearRule(board, next.start, next.key)); showToast("Added " + next.key + " in the FY list. Stay on this year — switch the dropdown when you want that year."); })}
          onDeleteYear={() => saveIfReady(async () => { const gone = fy; await taxApi.deleteYear(gone); setFy("2026-27"); setSlabsEditing(false); showToast("Removed " + gone); })}
          onSlab={(which, index, field, value) => saveIfReady(() => saveDraft(board, (_d, y) => {
            const key = which === "new" ? "newSlabs" : "oldSlabs";
            y[key] = JSON.parse(JSON.stringify(y[key] || board.cfg[key] || []));
            y[key][index] = { ...y[key][index], [field]: field === "rate" ? (Number(value) || 0) / 100 : Number(value) || 0 };
          }))}
          onCfg={(key, value) => patchYear({ [key]: Number(value) || 0 })}
          onRebate={(which, field, value) => saveIfReady(async () => {
            if (!board.extraYear) return;
            const rule = { ...(board.document.extraYears?.[fy] || extraYearRule(board, board.cfg.start, fy)) };
            const rebateKey = which === "new" ? "rebateNew" : "rebateOld";
            rule[rebateKey] = { ...(rule[rebateKey] || board.cfg[rebateKey] || {}), [field]: Number(value) || 0 };
            await taxApi.saveRule(fy, rule);
          })} /> : null}
      </main>
      <TaxHowModal how={how} board={board} onClose={() => setHow(null)} />
      <TaxFilingModal kind={filingKind} board={board} onClose={() => setFilingKind(null)} />
      <TaxColsModal open={colsOpen} year={year} onClose={() => setColsOpen(false)}
        onToggle={(key, checked) => saveIfReady(() => saveDraft(board, (_d, y) => { y.earnCols = { ...(y.earnCols || {}), [key]: checked }; }))} />
      <TaxPropModal draft={propDraft} onChange={setPropDraft} onClose={() => setPropDraft(null)}
        onSave={() => saveIfReady(async () => {
          const rec = { ...propDraft.property };
          if (!rec.hasLoan) { rec.interest = 0; rec.principal = 0; }
          if (rec.type === "self") rec.rent = 0;
          if (rec.id) await taxApi.updateProperty(rec.id, rec); else await taxApi.createProperty(fy, rec);
          setPropDraft(null); showToast("Property saved");
        })} />
      <input ref={backupRef} type="file" accept="application/json" hidden onChange={(e) => {
        const file = e.target.files[0]; if (!file) return;
        const reader = new FileReader();
        reader.onload = async () => {
          try {
            const data = JSON.parse(reader.result);
            if (!data || typeof data !== "object" || Array.isArray(data) || !data.years) { showToast("Bad file"); return; }
            await taxApi.backup(data); await reload(); showToast("Old backup loaded");
          } catch { showToast("Bad file"); }
        };
        reader.readAsText(file); e.target.value = "";
      }} />
      {toast ? <div className="toast show">{toast}</div> : null}
    </div>
  );
}

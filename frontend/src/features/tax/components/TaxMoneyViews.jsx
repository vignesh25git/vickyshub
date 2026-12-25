import { CG_KIND, INV_TYPES, money, numText } from "../taxFormat";
import { TaxStat } from "./TaxBits";

export function TaxAdvanceView({ year, total, onChange, onAdd, onDelete }) {
  return (
    <section className="view active">
      <div className="card"><div className="card-h">Advance tax payments made</div>
        <table className="ded"><thead><tr><th>Due / date</th><th>Amount</th><th>Note</th><th></th></tr></thead>
          <tbody>
            {(year.advance || []).map((row, index) => (
              <tr key={row.id || index}>
                <td><input value={row.due || ""} style={{ textAlign: "left", maxWidth: "none", width: "100%" }} onChange={(e) => onChange(index, "due", e.target.value)} /></td>
                <td><input value={row.amount || 0} onChange={(e) => onChange(index, "amount", e.target.value)} /></td>
                <td><input value={row.note || ""} style={{ textAlign: "left", maxWidth: "none", width: "100%" }} onChange={(e) => onChange(index, "note", e.target.value)} /></td>
                <td><button type="button" className="btn btn-g" onClick={() => onDelete(index)}>Remove</button></td>
              </tr>
            ))}
            <tr className="tot"><td>TOTAL</td><td className="num">{numText(total)}</td><td colSpan="2"></td></tr>
          </tbody>
        </table>
        <div className="card-b"><button type="button" className="btn btn-g" onClick={onAdd}>+ Add payment</button></div>
      </div>
      <p className="hint" style={{ marginTop: 10 }}>Payments you make yourself (not office TDS). They reduce the balance on Tax recovered & balance. Due dates are the usual instalments — change the amount when you pay. Extra rows can be removed.</p>
    </section>
  );
}

export function TaxOtherView({ year, total, onChange, onAdd, onDelete }) {
  return (
    <section className="view active">
      <div className="card"><div className="card-h">Other income</div>
        <table className="ded"><thead><tr><th>Source</th><th>Amount</th><th>80TTA</th><th></th></tr></thead>
          <tbody>
            {(year.otherIncome || []).map((row, index) => (
              <tr key={row.id || index}>
                <td><input value={row.name || ""} style={{ textAlign: "left", maxWidth: "none", width: "100%" }} onChange={(e) => onChange(index, "name", e.target.value)} /></td>
                <td><input value={row.amount || 0} onChange={(e) => onChange(index, "amount", e.target.value)} /></td>
                <td style={{ textAlign: "center" }}><input type="checkbox" checked={!!row.tta} onChange={(e) => onChange(index, "tta", e.target.checked)} /></td>
                <td><button type="button" className="btn btn-g" onClick={() => onDelete(index)}>Remove</button></td>
              </tr>
            ))}
            <tr className="tot"><td>TOTAL</td><td className="num">{numText(total)}</td><td colSpan="2"></td></tr>
          </tbody>
        </table>
        <div className="card-b"><button type="button" className="btn btn-g" onClick={onAdd}>+ Add source</button></div>
      </div>
      <p className="hint" style={{ marginTop: 10 }}>Savings-bank interest, FD interest, and anything else besides salary. Added to taxable income. Tick 80TTA on savings-bank interest (old regime only, ₹10,000 cap).</p>
    </section>
  );
}

export function TaxStocksView({ board, year, onSale, onDiv, onAddSale, onAddDiv, onDelSale, onDelDiv }) {
  const st = board.stock || {};
  const cg = board.compute.used.cg || {};
  return (
    <section className="view active">
      <div className="grid-3" style={{ marginBottom: 16 }}>
        <TaxStat label="Dividends (slabs)" value={st.dividends} mini="Added to taxable income" />
        <TaxStat label="Equity STCG / LTCG" value={`${money(Math.max(0, st.eqSt || 0))} / ${money(st.eqLt)}`} mini={`LTCG exempt ${money(board.cfg.ltcgEx)} · taxable ${money(cg.eqLtTaxable)} after loss set-off`} />
        <TaxStat label="Special-rate tax" value={cg.special} mini={`STCG ${Math.round((board.cfg.stcgEq || 0) * 100)}% · LTCG ${(board.cfg.ltcgEq || 0) * 100}% · cess extra on ITR`} />
      </div>
      <div className="card scroll" style={{ marginBottom: 16 }}>
        <div className="card-h">Stock / MF sales</div>
        <table className="ded"><thead><tr><th>Date</th><th>Scrip / fund</th><th>Qty</th><th>Sale value</th><th>Cost</th><th>Gain</th><th>Type</th><th></th></tr></thead>
          <tbody>
            {(board.sales || []).map((row, index) => (
              <tr key={row.sale.id || index}>
                <td><input value={row.sale.date || ""} style={{ textAlign: "left", maxWidth: 120 }} onChange={(e) => onSale(index, "date", e.target.value)} /></td>
                <td><input value={row.sale.name || ""} style={{ textAlign: "left", maxWidth: "none", width: "100%" }} onChange={(e) => onSale(index, "name", e.target.value)} /></td>
                <td><input value={row.sale.qty || 0} onChange={(e) => onSale(index, "qty", e.target.value)} /></td>
                <td><input value={row.sale.sale || 0} onChange={(e) => onSale(index, "sale", e.target.value)} /></td>
                <td><input value={row.sale.cost || 0} onChange={(e) => onSale(index, "cost", e.target.value)} /></td>
                <td className="num">{numText(row.gain)}</td>
                <td><select value={row.sale.kind || "eq-st"} onChange={(e) => onSale(index, "kind", e.target.value)}>{CG_KIND.map(([k, l]) => <option key={k} value={k}>{l}</option>)}</select></td>
                <td><button type="button" className="btn btn-g" onClick={() => onDelSale(index)}>Remove</button></td>
              </tr>
            ))}
            <tr className="tot"><td colSpan="5">TOTAL GAIN</td><td className="num">{numText(board.saleGain)}</td><td colSpan="2"></td></tr>
          </tbody>
        </table>
        <div className="card-b"><button type="button" className="btn btn-g" onClick={onAddSale}>+ Add sale</button></div>
      </div>
      <div className="card">
        <div className="card-h">Dividends</div>
        <table className="ded"><thead><tr><th>Source / company</th><th>Amount</th><th></th></tr></thead>
          <tbody>
            {(year.dividends || []).map((row, index) => (
              <tr key={row.id || index}>
                <td><input value={row.source || ""} style={{ textAlign: "left", maxWidth: "none", width: "100%" }} onChange={(e) => onDiv(index, "source", e.target.value)} /></td>
                <td><input value={row.amount || 0} onChange={(e) => onDiv(index, "amount", e.target.value)} /></td>
                <td><button type="button" className="btn btn-g" onClick={() => onDelDiv(index)}>Remove</button></td>
              </tr>
            ))}
            <tr className="tot"><td>TOTAL</td><td className="num">{numText(board.dividendTotal)}</td><td></td></tr>
          </tbody>
        </table>
        <div className="card-b"><button type="button" className="btn btn-g" onClick={onAddDiv}>+ Add dividend</button></div>
      </div>
      <p className="hint" style={{ marginTop: 10 }}>Sale value minus cost is the gain. Equity STCG is taxed at a special rate (111A). Equity LTCG is 112A — first ₹1.25 lakh exempt (from FY 2025–26), then a special rate. Other STCG goes into slab income. Other LTCG is taxed at a special rate. Dividends are slab income. None of this is in office TDS / Form 16.</p>
    </section>
  );
}

export function TaxInvestView({ board, form, sell, onForm, onAdd, onSell, onSellForm, onSellSave, onSellCancel, onRemove }) {
  return (
    <section className="view active">
      <div className="card" style={{ marginBottom: 16 }}>
        <div className="card-h">Add a purchase</div>
        <div className="card-b toolbar" style={{ margin: 0, alignItems: "flex-end" }}>
          <label className="hint">Type<br /><select value={form.type} onChange={(e) => onForm({ ...form, type: e.target.value })}>{INV_TYPES.map(([k, l]) => <option key={k} value={k}>{l}</option>)}</select></label>
          <label className="hint">Name<br /><input type="text" value={form.name} onChange={(e) => onForm({ ...form, name: e.target.value })} /></label>
          <label className="hint">Buy date<br /><input type="date" className="inp" value={form.date} onChange={(e) => onForm({ ...form, date: e.target.value })} /></label>
          <label className="hint">Quantity / units<br /><input type="number" min="0" step="any" value={form.qty} onChange={(e) => onForm({ ...form, qty: e.target.value })} /></label>
          <label className="hint">Buy price per unit<br /><input type="number" min="0" step="any" value={form.price} onChange={(e) => onForm({ ...form, price: e.target.value })} /></label>
          <label className="hint">Buy charges (total)<br /><input type="number" min="0" step="any" value={form.charges} onChange={(e) => onForm({ ...form, charges: e.target.value })} /></label>
          <label className="hint">31 Jan 2018 price (equity bought before Feb 2018)<br /><input type="number" min="0" step="any" value={form.fmv} onChange={(e) => onForm({ ...form, fmv: e.target.value })} /></label>
          <button type="button" className="btn btn-p" onClick={onAdd}>+ Add</button>
        </div>
      </div>
      <div className="card scroll" style={{ marginBottom: 16 }}><div className="card-h">Holdings</div>
        {(board.holdingGroups || []).length ? (
          <table className="ded"><thead><tr><th>Name</th><th>Type</th><th>Units held</th><th>Cost</th><th></th></tr></thead>
            <tbody>{board.holdingGroups.map((g) => <tr key={g.key}><td>{g.name}</td><td className="num">{g.typeLabel}</td><td className="num">{g.qty}</td><td className="num">{money(g.cost)}</td><td className="num"><button type="button" className="btn btn-g" onClick={() => onSell(g)}>Sell</button></td></tr>)}</tbody>
          </table>
        ) : <div className="card-b hint">Nothing held yet. Add a purchase above.</div>}
      </div>
      {sell ? (
        <div className="card" style={{ marginBottom: 16 }}>
          <div className="card-h">Sell {sell.name}</div>
          <div className="card-b toolbar" style={{ margin: 0, alignItems: "flex-end" }}>
            <label className="hint">Sale date<br /><input type="date" className="inp" value={sell.date} onChange={(e) => onSellForm({ ...sell, date: e.target.value })} /></label>
            <label className="hint">Quantity<br /><input type="number" min="0" step="any" value={sell.qty} onChange={(e) => onSellForm({ ...sell, qty: e.target.value })} /></label>
            <label className="hint">Sale price per unit<br /><input type="number" min="0" step="any" value={sell.price} onChange={(e) => onSellForm({ ...sell, price: e.target.value })} /></label>
            <label className="hint">Brokerage etc. (not STT)<br /><input type="number" min="0" step="any" value={sell.charges} onChange={(e) => onSellForm({ ...sell, charges: e.target.value })} /></label>
            <button type="button" className="btn btn-p" onClick={onSellSave}>Record sale</button>
            <button type="button" className="btn btn-g" onClick={onSellCancel}>Cancel</button>
          </div>
        </div>
      ) : null}
      <div className="card scroll"><div className="card-h">Purchases</div>
        {(board.holdings || []).length ? (
          <table className="ded"><thead><tr><th>Name</th><th>Buy date</th><th>Bought</th><th>Price</th><th>Left</th><th></th></tr></thead>
            <tbody>{board.holdings.map((row) => <tr key={row.holding.id}><td>{row.holding.name}</td><td className="num">{row.holding.date}</td><td className="num">{row.holding.qty}</td><td className="num">{row.holding.price}</td><td className="num">{row.leftQty}</td><td className="num">{row.canRemove ? <button type="button" className="btn btn-g" onClick={() => onRemove(row.holding)}>Remove</button> : <span className="hint">has sales</span>}</td></tr>)}</tbody>
          </table>
        ) : <div className="card-b hint">No purchases recorded.</div>}
      </div>
      <p className="hint" style={{ marginTop: 10 }}>Selling uses your oldest units first (FIFO) and adds the sale to Stocks & gains in the financial year of the sale date. To undo a sale, remove its row there. Keep each demat account under its own name (e.g. "INFY - Zerodha"), as FIFO applies per account. Not covered: property, crypto, SGBs, international funds, bonus or split adjustments, losses carried from earlier years.</p>
    </section>
  );
}

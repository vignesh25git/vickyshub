import { money } from "../taxFormat";
import { TaxRow } from "./TaxBits";

export default function TaxCompView({ board, onHow }) {
  const r = board.compute;
  const tds = board.officeTds.recoveredTds;
  return (
    <section className="view active">
      <div className="grid-2" style={{ gridTemplateColumns: "repeat(auto-fit,minmax(320px,1fr))" }}>
        <Column title="Office (Form 16)" pack={r.office} office tds={tds} adv={0} board={board} onHow={onHow} />
        <Column title="ITR" pack={r.used} tds={tds} adv={board.advanceTotal} board={board} onHow={onHow} />
      </div>
      <p className="hint" style={{ marginTop: 12 }}>Office = salary only, as on Form 16. ITR = salary plus properties, other income, dividends and capital gains. The New / Old regime buttons apply to both.</p>
    </section>
  );
}

function Column({ title, pack, office, tds, adv, board, onHow }) {
  const r = board.compute;
  const newOn = board.year.regime === "new";
  const bal = (pack.total || 0) - (tds || 0) - (adv || 0);
  const line = (key, label, value, bold) => (
    <div className={"row" + (bold ? " b" : "")}>
      <span>{label}</span>
      <span style={{ display: "flex", gap: 10, alignItems: "center" }}>
        <span className="num">{value < 0 ? "− " : ""}{money(Math.abs(value || 0))}</span>
        <button type="button" className="btn btn-g" style={{ padding: "2px 8px", fontSize: 11 }} onClick={() => onHow({ title: (office ? "Office" : "ITR") + ": " + label.replace("Less: ", ""), key, office })}>How?</button>
      </span>
    </div>
  );
  return (
    <div className="card"><div className="card-h">{title}</div><div className="card-b ledger">
      <div className="ital">Salary</div>
      {line("gross", "Gross salary", r.t.gross)}
      {line("std", "Less: standard deduction", Math.min(pack.std || 0, r.t.gross || 0))}
      {line("hra", "Less: HRA exemption", pack.hraEx)}
      {line("food", "Less: food exemption", pack.foodEx)}
      {line("pt", "Less: professional tax", board.year.extra?.profTax)}
      <div className="ital">Other heads</div>
      {line("hp", "House property", pack.hp)}
      {line("other", "Interest and other income", (pack.otherInc || 0) - (pack.dividend || 0) - (pack.otSt || 0))}
      {line("div", "Dividends", pack.dividend)}
      {line("otst", "Short-term gains taxed at slab rates", pack.otSt)}
      {line("gti", "Gross total income", pack.gti, true)}
      <div className="ital">{newOn ? "Deductions (new regime allows only employer NPS)" : "Deductions"}</div>
      {line("c80", "80C", pack.c80)}
      {line("nps1b", "80CCD(1B)", pack.nps1b)}
      {line("nps2", "80CCD(2) employer NPS", pack.nps2)}
      {line("via", "Chapter VI-A", pack.via)}
      {line("tta", "80TTA", pack.tta)}
      {line("ti", "Total income taxed at slab rates", pack.ti, true)}
      <div className="ital">Tax</div>
      {line("slab", "Tax on slabs", pack.tax)}
      {line("rebate", "Less: 87A rebate / marginal relief", pack.rebateAmt)}
      {line("eqst", "Equity STCG tax (111A)", pack.cg?.eqSt)}
      {line("eqlt", "Equity LTCG tax (112A)", pack.cg?.eqLt)}
      {line("otlt", "Other LTCG tax", pack.cg?.otLt)}
      {line("cess", "Health & education cess", pack.cess)}
      {line("total", "Total tax", pack.total, true)}
      <div className="ital">Paid and balance</div>
      {line("tds", "TDS cut by office", tds)}
      {line("adv", "Advance tax", adv)}
      {line("bal", bal >= 0 ? "Balance payable" : "Refund", Math.abs(bal), true)}
    </div></div>
  );
}

export function TaxHowModal({ how, board, onClose }) {
  if (!how) return null;
  const pack = how.office ? board.compute.office : board.compute.used;
  return (
    <div className="modal-back show" onClick={onClose}>
      <div className="modal" role="dialog" aria-modal="true" onClick={(e) => e.stopPropagation()}>
        <div className="modal-h"><span>{how.title}</span><button type="button" className="btn btn-g" onClick={onClose}>Close</button></div>
        <div className="modal-b">
          <p className="hint">These figures come from the server computation for this financial year.</p>
          <TaxRow label="Gross salary" value={board.compute.t.gross} />
          <TaxRow label="Standard deduction" value={pack.std} />
          <TaxRow label="HRA exemption" value={pack.hraEx} />
          <TaxRow label="Food exemption" value={pack.foodEx} />
          <TaxRow label="House property" value={pack.hp} />
          <TaxRow label="Total income" value={pack.ti} bold />
          <TaxRow label="Tax on slabs" value={pack.tax} />
          <TaxRow label="87A rebate" value={pack.rebateAmt} />
          <TaxRow label="Cess" value={pack.cess} />
          <TaxRow label="Total tax" value={pack.total} bold />
        </div>
        <div className="modal-f"><button type="button" className="btn btn-g" onClick={onClose}>Close</button></div>
      </div>
    </div>
  );
}

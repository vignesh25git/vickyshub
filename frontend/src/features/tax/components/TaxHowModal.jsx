import { C80, MONTHS, VIA, money } from "../taxFormat";
import { TaxRow } from "./TaxBits";
import { SlabCard } from "./TaxDetailsView";

function MonthList({ months, field }) {
  return (months || []).map((month, index) => (
    <TaxRow key={MONTHS[index]} label={MONTHS[index]} value={month?.[field]} />
  ));
}

export default function TaxHowModal({ how, board, onClose }) {
  if (!how) return null;
  const pack = how.office ? board.compute.office : board.compute.used;
  const year = board.year;
  const months = board.compute.months || year.months || [];
  const newOn = year.regime === "new";
  const tds = board.officeTds.recoveredTds;
  const adv = how.office ? 0 : board.advanceTotal;
  const bal = (pack.total || 0) - (tds || 0) - (adv || 0);
  const slabs = newOn ? board.cfg.newSlabRows : board.cfg.oldSlabRows;
  const rebate = newOn ? board.cfg.rebateNew : board.cfg.rebateOld;
  return (
    <div className="modal-back show" onClick={onClose}>
      <div className="modal" role="dialog" aria-modal="true" onClick={(e) => e.stopPropagation()}>
        <div className="modal-h"><span>{how.title}</span><button type="button" className="btn btn-g" onClick={onClose}>Close</button></div>
        <div className="modal-b ledger">
          {how.key === "gross" ? <>
            <TaxRow label="Basic" value={board.compute.t.basic} /><TaxRow label="HRA" value={board.compute.t.hra} />
            <TaxRow label="Special allowance" value={board.compute.t.special} /><TaxRow label="Conveyance" value={board.compute.t.conveyance} />
            <TaxRow label="Medical" value={board.compute.t.medical} /><TaxRow label="Special payout" value={board.compute.t.payout} />
            <TaxRow label="Arrears" value={board.compute.t.arrears} />
            {year.foodAddToGross ? <TaxRow label="Food" value={board.compute.t.food} /> : null}
            <TaxRow label="Gross salary" value={board.compute.t.gross} bold />
          </> : null}
          {how.key === "std" ? <><TaxRow label="Standard deduction for this regime" value={pack.std} /><TaxRow label="Allowed (cannot exceed gross salary)" value={Math.min(pack.std || 0, board.compute.t.gross || 0)} bold /></> : null}
          {how.key === "hra" ? (newOn ? <p className="hint">HRA exemption is not allowed in the new regime.</p> : <><p className="hint">Each month uses the lowest of HRA received, rent minus 10% of basic, and {year.metro ? 50 : 40}% of basic. Rent paid for the year: {money(year.extra?.rentPaid)}.</p><MonthList months={months} field="hraEx" /><TaxRow label="Total" value={pack.hraEx} bold /></>) : null}
          {how.key === "food" ? (newOn && !board.cfg.foodNew ? <p className="hint">Food exemption is not applied in the new regime for this year.</p> : <><p className="hint">Each month: food amount, up to {money(board.cfg.foodCap)}.</p><MonthList months={months} field="foodEx" /><TaxRow label="Total" value={pack.foodEx} bold /></>) : null}
          {how.key === "pt" ? (year.ptDeduct === false ? <p className="hint">The profession tax switch is off, so it is not deducted.</p> : <><MonthList months={months} field="pt" /><TaxRow label="Total" value={year.extra?.profTax} bold /></>) : null}
          {how.key === "hp" ? (how.office ? <p className="hint">Not part of the office view, which covers salary only.</p> : <>{(board.properties || []).filter((row) => row.inCalc).map((row) => <TaxRow key={row.property.id || row.property.name} label={row.property.name || "Property"} value={newOn ? row.netNew : row.netOld} />)}<TaxRow label="Counted in tax" value={pack.hp} bold /><p className="hint">{newOn ? "New regime: a net house property loss is not set off against other income." : "Old regime: loss set off against other income is limited to ₹2,00,000."}</p></>) : null}
          {how.key === "other" ? (how.office ? <p className="hint">Not part of the office view, which covers salary only.</p> : <>{(year.otherIncome || []).map((row) => <TaxRow key={row.id || row.name} label={row.name} value={row.amount} />)}<TaxRow label="Total" value={(pack.otherInc || 0) - (pack.dividend || 0) - (pack.otSt || 0)} bold /></>) : null}
          {how.key === "div" ? (how.office ? <p className="hint">Not part of the office view, which covers salary only.</p> : <>{(year.dividends || []).map((row) => <TaxRow key={row.id || row.source} label={row.source || "Dividend"} value={row.amount} />)}<TaxRow label="Total" value={pack.dividend} bold /></>) : null}
          {how.key === "otst" ? <>{(board.sales || []).filter((row) => (row.sale.kind || "eq-st") === "ot-st").map((row) => <TaxRow key={row.sale.id || row.sale.name} label={(row.sale.name || "Sale") + " " + (row.sale.date || "")} value={row.gain} />)}<TaxRow label="Added to slab income after loss set-off" value={pack.otSt} bold /></> : null}
          {how.key === "gti" ? <><TaxRow label="Gross salary" value={board.compute.t.gross} /><TaxRow label="Less standard deduction" value={Math.min(pack.std || 0, board.compute.t.gross || 0)} /><TaxRow label="Less HRA exemption" value={pack.hraEx} /><TaxRow label="Less food exemption" value={pack.foodEx} /><TaxRow label="Less professional tax" value={year.extra?.profTax} /><TaxRow label="House property" value={pack.hp} /><TaxRow label="Other income, dividends, slab-rate gains" value={pack.otherInc} /><TaxRow label="Gross total income" value={pack.gti} bold /></> : null}
          {how.key === "c80" ? (newOn ? <p className="hint">80C is not allowed in the new regime.</p> : <>{C80.filter(([key]) => !(how.office && key === "hlPrincipal")).map(([key, label]) => <TaxRow key={key} label={label} value={Number(year.c80?.[key]?.a || 0) + Number(year.c80?.[key]?.d || 0)} />)}{!how.office ? <TaxRow label="Home loan principal, previous employment" value={year.extra?.houseLoanPrev} /> : null}<TaxRow label="Allowed (limit ₹1,50,000)" value={pack.c80} bold /></>) : null}
          {how.key === "nps1b" ? (newOn ? <p className="hint">80CCD(1B) is not allowed in the new regime.</p> : <><TaxRow label="NPS entered" value={Number(year.ccd?.nps1b?.a || 0) + Number(year.ccd?.nps1b?.d || 0) + Number(year.ccd?.nps1b?.pe || 0)} /><TaxRow label="Allowed (limit ₹50,000)" value={pack.nps1b} bold /></>) : null}
          {how.key === "nps2" ? <TaxRow label="Employer NPS entered" value={pack.nps2} /> : null}
          {how.key === "via" ? (newOn ? <p className="hint">Chapter VI-A deductions are not allowed in the new regime.</p> : <>{VIA.map(([key, label]) => <TaxRow key={key} label={label} value={Number(year.via?.[key]?.a || 0) + Number(year.via?.[key]?.d || 0) + Number(year.via?.[key]?.pe || 0)} />)}<TaxRow label="Education loan interest" value={year.extra?.eduLoan} /><TaxRow label="Donation" value={year.extra?.donation} /><TaxRow label="Total" value={pack.via} bold /></>) : null}
          {how.key === "tta" ? (how.office || newOn ? <p className="hint">{how.office ? "Not part of the office view, which covers salary only." : "80TTA is not allowed in the new regime."}</p> : <><p className="hint">Savings bank interest, up to ₹10,000.</p><TaxRow label="Allowed" value={pack.tta} bold /></>) : null}
          {how.key === "ti" ? <><TaxRow label="Gross total income" value={pack.gti} /><TaxRow label="Less deductions" value={(pack.c80 || 0) + (pack.nps1b || 0) + (pack.nps2 || 0) + (pack.via || 0) + (pack.tta || 0)} /><TaxRow label="Total income, rounded (not below zero)" value={pack.ti} bold /></> : null}
          {how.key === "slab" ? <SlabCard pack={pack} slabs={slabs} /> : null}
          {how.key === "rebate" ? <><p className="hint">Rebate applies when total income is up to {money(rebate?.limit)}, to a maximum of {money(rebate?.max)}.{newOn ? " Just above that limit, marginal relief keeps the tax no higher than the income over the limit." : ""}</p><TaxRow label="Total income" value={pack.ti} /><TaxRow label="Tax on slabs" value={pack.tax} /><TaxRow label="Rebate or relief" value={pack.rebateAmt} bold /></> : null}
          {how.key === "eqst" || how.key === "eqlt" || how.key === "otlt" ? <CgHow how={how} board={board} pack={pack} /> : null}
          {how.key === "cess" ? <><TaxRow label="Slab tax after rebate" value={(pack.tax || 0) - (pack.rebateAmt || 0)} /><TaxRow label="Capital gains tax" value={pack.cg?.special} /><TaxRow label="4% of the two together" value={pack.cess} bold /></> : null}
          {how.key === "total" ? <><TaxRow label="Slab tax after rebate" value={(pack.tax || 0) - (pack.rebateAmt || 0)} /><TaxRow label="Capital gains tax" value={pack.cg?.special} /><TaxRow label="Cess" value={pack.cess} /><TaxRow label="Total tax, rounded" value={pack.total} bold /></> : null}
          {how.key === "tds" ? <><MonthList months={months} field="it" /><TaxRow label="Total" value={tds} bold /></> : null}
          {how.key === "adv" ? (how.office ? <p className="hint">Advance tax is counted on the ITR side only.</p> : <>{(year.advance || []).map((row) => <TaxRow key={row.id || row.due} label={row.due} value={row.amount} />)}<TaxRow label="Total" value={adv} bold /></>) : null}
          {how.key === "bal" ? <><TaxRow label="Total tax" value={pack.total} /><TaxRow label="Less TDS" value={tds} /><TaxRow label="Less advance tax" value={adv} /><TaxRow label={bal >= 0 ? "Balance payable" : "Refund"} value={Math.abs(bal)} bold /></> : null}
        </div>
        <div className="modal-f"><button type="button" className="btn btn-g" onClick={onClose}>Close</button></div>
      </div>
    </div>
  );
}

function CgHow({ how, board, pack }) {
  const kind = how.key === "eqst" ? "eq-st" : how.key === "eqlt" ? "eq-lt" : "ot-lt";
  const tax = how.key === "eqst" ? pack.cg?.eqSt : how.key === "eqlt" ? pack.cg?.eqLt : pack.cg?.otLt;
  const rate = how.key === "eqst" ? board.cfg.stcgEq : how.key === "eqlt" ? board.cfg.ltcgEq : board.cfg.ltcgOt;
  return (
    <>
      {(board.sales || []).filter((row) => (row.sale.kind || "eq-st") === kind).map((row) => (
        <TaxRow key={row.sale.id || row.sale.name} label={(row.sale.name || "Sale") + " " + (row.sale.date || "")} value={row.gain} />
      ))}
      {how.key === "eqlt" ? <TaxRow label="Less exempt limit" value={Math.min(board.cfg.ltcgEx || 0, Math.max(0, board.stock?.eqLt || 0))} /> : null}
      <TaxRow label={`Taxable at ${Math.round((rate || 0) * 1000) / 10}%`} value={tax} bold />
      <p className="hint">Cess is added on the cess line.</p>
    </>
  );
}

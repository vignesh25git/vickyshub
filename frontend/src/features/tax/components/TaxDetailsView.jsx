import { money } from "../taxFormat";
import { TaxMaybe, TaxRow, TaxStat } from "./TaxBits";

function tdsHtml(p) {
  if (!p?.next) return { label: "TDS plan", value: money(p?.recovered), mini: "All 12 months have TDS entered" };
  if (p.remain <= 0) return { label: "For " + p.next, value: "₹0", mini: "TDS already covers the tax" + (p.lastName ? " · last entry " + p.lastName : "") };
  return { label: "Planned TDS for " + p.next, value: money(p.planned), mini: (p.lastName ? "TDS till " + p.lastName + " · " : "No TDS yet · ") + p.leftMonths + " month" + (p.leftMonths === 1 ? "" : "s") + " left · remaining " + money(p.remain) + " ÷ " + p.leftMonths };
}

export default function TaxDetailsView({ board, taxTab, onTab }) {
  const r = board.compute;
  const d = board.year;
  const p = board.officeTds;
  const tds = tdsHtml(p);
  const newOn = d.regime === "new";
  const taken = (r.office.std || 0) + (r.office.foodEx || 0) + (r.office.hraEx || 0) + Number(d.extra?.profTax || 0);
  return (
    <section className="view active">
      <div className="note-bar">
        {newOn
          ? <><strong>New regime is on.</strong> Standard deduction, food (up to the cap), employer NPS 80CCD(2) and professional tax reduce income. <strong>80C (including PF), 80D, HRA, 80CCD(1B), 80TTA and house-property loss do not.</strong> Open Deductions / enter rent for HRA, then switch to <strong>Old regime</strong> to see those apply.</>
          : <><strong>Old regime is on.</strong> 80C (PF from Earnings is included, capped at ₹1.5 lakh), 80D, HRA (needs rent paid), 80CCD(1B), 80TTA on savings interest and house-property loss can reduce income. Food exemption still applies.</>}
      </div>
      <div className="grid-3">
        <TaxStat label="New regime tax" value={r.officeNew.total} mini={board.cheaper === "new" ? "Cheaper this year" : "Higher"} win={d.regime === "new"} />
        <TaxStat label="Old regime tax" value={r.officeOld.total} mini={board.cheaper === "old" ? "Cheaper this year" : "Higher"} win={d.regime === "old"} />
        <TaxStat label={tds.label} value={tds.value} mini={tds.mini} />
      </div>
      <div className="sub-tabs" style={{ marginTop: 16 }}>
        {[["add", "Add"], ["deduct", "Deduct"], ["compute", "Computation"], ["recovered", "Tax recovered & balance"], ["howtax", "Tax on total income"]].map(([id, label]) => (
          <button key={id} type="button" className={"sub-tab" + (taxTab === id ? " active" : "")} onClick={() => onTab(id)}>{label}</button>
        ))}
      </div>
      {taxTab === "add" ? (
        <div className="card"><div className="card-h">Add</div><div className="card-b ledger">
          <div className="hint" style={{ marginBottom: 8 }}>Gross salary — {d.employer} (office view — no property, other income or stock gains)</div>
          <TaxRow label="Salary (Basic, HRA, allowances, arrears)" value={r.t.grossCore} />
          {d.foodAddToGross ? <TaxRow label="Food added on top of salary" value={r.t.food} /> : <TaxRow label="Food (already inside salary)" value={r.t.food} skip hint="Exemption only — not added again to gross. That is why tax can fall." />}
          <TaxRow label="Gross for tax" value={r.t.gross} bold />
        </div></div>
      ) : null}
      {taxTab === "deduct" ? (
        <div className="card"><div className="card-h">Deduct</div><div className="card-b ledger">
          <div className="ital">Taken off salary in this regime</div>
          <TaxRow label="Professional tax" value={d.extra?.profTax} />
          <TaxRow label="Standard deduction" value={r.office.std} bold />
          <TaxRow label="Food / meal voucher exemption" value={r.office.foodEx} />
          <TaxMaybe label="HRA exemption" applied={r.office.hraEx} declared={r.declared.hra} blocked={newOn} />
          <TaxRow label="Total deducted here" value={taken} bold />
        </div></div>
      ) : null}
      {taxTab === "compute" ? (
        <div className="card"><div className="card-h">Computation</div><div className="card-b ledger">
          <TaxRow label="Standard deduction" value={r.office.std} bold />
          <div className="ital">Allowance exempt under Sec 10 / perquisite rules</div>
          <TaxMaybe label="HRA exemption" applied={r.office.hraEx} declared={r.declared.hra} blocked={newOn} />
          <TaxRow label="Food / meal voucher exemption" value={r.office.foodEx} />
          <TaxMaybe label="Deductions from income — Sec 80C (restricted to ₹1.5 lakh)" applied={r.office.c80} declared={r.declared.c80OfficeRaw} blocked={newOn} />
          <TaxMaybe label="Deductions from income — Sec 80CCD (1B)" applied={r.office.nps1b} declared={r.declared.nps1b} blocked={newOn} />
          <TaxRow label="Deductions from income — Sec 80CCD (2) employer NPS" value={r.office.nps2} />
          <TaxMaybe label="Deductions from income — Chapter VI-A" applied={r.office.via} declared={r.declared.via} blocked={newOn} />
          <TaxRow label="Total income (rounded)" value={r.office.ti} bold />
          <TaxRow label="Tax on total income (slabs)" value={r.office.tax} />
          <TaxRow label="Deduction from tax — sec 87A" value={r.office.rebateAmt} />
          <TaxRow label="Surcharge" value={0} />
          <TaxRow label="Health & education cess" value={r.office.cess} />
          <TaxRow label="Total income tax (rounded)" value={r.office.total} bold />
        </div></div>
      ) : null}
      {taxTab === "recovered" ? (
        <div className="card"><div className="card-h">Tax recovered & balance</div><div className="card-b ledger">
          <div className="ital">Income tax already paid (salary TDS only — advance tax is tracked on the ITR view)</div>
          <TaxRow label={(d.employer || "Employer") + " — TDS"} value={p.recoveredTds} bold />
          {p.next ? <TaxRow label={"Planned TDS for " + p.next} value={Math.max(0, p.planned)} bold /> : null}
          <TaxRow label={p.remain >= 0 ? "Income tax payable — balance" : "Refund (paid exceeds tax)"} value={Math.abs(p.remain)} bold />
        </div></div>
      ) : null}
      {taxTab === "howtax" ? (
        <>
          <p className="hint" style={{ marginBottom: 12 }}>This is only the slab tax on <strong>total income</strong> (the figure after deductions). 87A rebate, cess and capital-gains special rates come after this — see Computation.</p>
          <div className="grid-2">
            <SlabCard title="New regime (office view)" pack={r.officeNew} slabs={board.cfg.newSlabRows} />
            <SlabCard title="Old regime (office view)" pack={r.officeOld} slabs={board.cfg.oldSlabRows} />
          </div>
        </>
      ) : null}
      <p className="hint" style={{ marginTop: 14 }}>Planning estimate. 4% cess included. Confirm against Form 16 before filing. Each financial year is saved separately for the signed-in person.</p>
    </section>
  );
}

export function SlabCard({ title, pack, slabs }) {
  return (
    <div className="card">{title ? <div className="card-h">{title}</div> : null}<div className="card-b">
      <TaxRow label="Total income" value={pack.ti} bold />
      <table className="ded" style={{ marginTop: 10 }}>
        <thead><tr><th>Slab</th><th>Income in this slab</th><th>Rate</th><th>Tax</th></tr></thead>
        <tbody>
          {(slabs || []).map((slab) => {
            const used = (pack.rows || []).find((row) => Math.abs((row.rate || 0) - (slab.rate || 0)) < 1e-9);
            return (
              <tr key={slab.range} className={used ? "" : "skip"}>
                <td>{slab.range}</td>
                <td className="num">{Math.round(used?.amt || 0).toLocaleString("en-IN")}</td>
                <td className="num">{slab.ratePct}%</td>
                <td className="num">{Math.round(used?.tax || 0).toLocaleString("en-IN")}</td>
              </tr>
            );
          })}
          <tr className="tot"><td colSpan="3">Tax on total income</td><td className="num">{Math.round(pack.tax || 0).toLocaleString("en-IN")}</td></tr>
        </tbody>
      </table>
      <p className="hint" style={{ marginTop: 10 }}>Each row is income that falls in that band × the rate. Unused slabs show ₹0. Rebate 87A {money(pack.rebateAmt)} is not in this total.</p>
    </div></div>
  );
}

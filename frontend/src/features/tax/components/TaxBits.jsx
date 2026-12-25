import { money } from "../taxFormat";

export function TaxRow({ label, value, bold, skip, hint }) {
  return (
    <div className={"row" + (bold ? " b" : "") + (skip ? " skip" : "")}>
      <span>{label}{hint ? <small>{hint}</small> : null}</span>
      <span className="num">{money(value)}</span>
    </div>
  );
}

export function TaxMaybe({ label, applied, declared, blocked }) {
  if (blocked && declared > 0) return <TaxRow label={label} value={0} skip hint={`Entered ${money(declared)} — not allowed in new regime. Switch to Old regime to apply.`} />;
  if (blocked) return <TaxRow label={label} value={0} skip hint="Not allowed in new regime" />;
  return <TaxRow label={label} value={applied} />;
}

export function TaxStat({ label, value, mini, win }) {
  return (
    <div className={"card stat" + (win ? " win" : "")}>
      <div className="lbl">{label}</div>
      <div className="val">{typeof value === "string" ? value : money(value)}</div>
      {mini ? <div className="mini">{mini}</div> : null}
    </div>
  );
}

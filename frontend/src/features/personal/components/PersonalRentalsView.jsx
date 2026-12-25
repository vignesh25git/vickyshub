import { formatDate, money } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";

export default function PersonalRentalsView({ rows, stats, onAdd, onEdit, onDelete, onPay, currency }) {
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Rentals</h1><p>Flats rented out, tenants, rent received, and agreements</p></div>
        <button className="btn btn-primary" onClick={onAdd}>+ Add Rental</button>
      </div>
      <div className="grid grid-3" style={{ marginBottom: 16 }}>
        <div className="card stat-card"><div className="label">Flats rented</div><div className="value">{stats?.rentedCount || 0}</div><div className="sub">{stats?.vacantCount || 0} vacant</div></div>
        <div className="card stat-card"><div className="label">Rent collected</div><div className="value">{stats?.collectedCount || 0} / {stats?.rentedCount || 0}</div><div className="sub">current billing cycle</div></div>
        <div className={"card stat-card" + (stats?.expiringSoon ? " alert" : "")}><div className="label">Next agreement expiry</div><div className="value" style={{ fontSize: 20 }}>{stats?.nextExpiry ? formatDate(stats.nextExpiry) : "—"}</div><div className="sub">{stats?.nextTitle ? stats.nextTitle + (stats.expiringSoon && stats.nextStatus ? " · " + stats.nextStatus : "") : "No agreements"}</div></div>
      </div>
      <div className="card">
        <EmptyTable empty="No rentals yet — add a flat you rent out">
          {(rows || []).length ? (
            <table>
              <thead><tr><th>Flat</th><th>Tenant</th><th>Collection</th><th>Agreement</th><th>Rent status</th><th></th></tr></thead>
              <tbody>
                {rows.map((row) => {
                  const rental = row.rental;
                  const vacant = rental.status === "vacant";
                  const subLine = [rental.phone, rental.rentAmount ? money(rental.rentAmount, currency) : ""].filter(Boolean).join(" · ");
                  return (
                    <tr key={rental.id}>
                      <td><strong>{rental.title}</strong></td>
                      <td>{rental.tenant || "—"}{subLine ? <div className="muted">{subLine}</div> : null}</td>
                      <td><span className={"pill " + ((rental.rentTiming || "upfront") === "after" ? "pill-info" : "pill-muted")}>{row.timingLabel}</span>{!vacant ? <div className="muted">due on the {row.dueDayLabel}</div> : null}</td>
                      <td>{row.agreement ? <><span className={"pill " + row.agreement.pill}>{row.agreement.label}</span><div className="muted">till {formatDate(rental.agreementEnd)}</div></> : <span className="muted">—</span>}</td>
                      <td>{vacant ? <span className="muted">—</span> : <span className={"pill " + row.rentPill}>{row.rentLabel}</span>}</td>
                      <PersonalActions
                        extra={!vacant && !row.rentPaid ? <button className="btn btn-ok btn-sm" onClick={() => onPay(row)}>Mark received</button> : null}
                        onEdit={() => onEdit(rental)}
                        onDelete={() => onDelete(rental)}
                      />
                    </tr>
                  );
                })}
              </tbody>
            </table>
          ) : null}
        </EmptyTable>
      </div>
    </section>
  );
}

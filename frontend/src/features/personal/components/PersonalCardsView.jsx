import { formatDate } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";

export default function PersonalCardsView({ rows, stats, onAdd, onEdit, onDelete, onPay, onNoDue }) {
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Credit Cards</h1><p>Billing cycles, statement dates, and due dates — not transactions</p></div>
        <button className="btn btn-primary" onClick={onAdd}>+ Add Card</button>
      </div>
      <div className="grid grid-3" style={{ marginBottom: 16 }}>
        <div className="card stat-card"><div className="label">Cards tracked</div><div className="value">{stats?.cardCount || 0}</div><div className="sub">{stats?.unpaidCount || 0} with open dues</div></div>
        <div className={"card stat-card" + (stats?.dueSoonCount ? " alert" : "")}><div className="label">Due in 7 days</div><div className="value">{stats?.dueSoonCount || 0}</div><div className="sub">unpaid statements</div></div>
        <div className="card stat-card"><div className="label">Payments logged</div><div className="value">{stats?.paymentCount || 0}</div><div className="sub">all time</div></div>
      </div>
      <div className="card">
        <EmptyTable empty="No credit cards yet — add one to track billing cycles">
          {(rows || []).length ? (
            <table>
              <thead><tr><th>Card</th><th>Billing period</th><th>Statement</th><th>Generated?</th><th>Due</th><th>Status</th><th></th></tr></thead>
              <tbody>
                {rows.map((row) => {
                  const card = row.card;
                  const cycle = card.openCycle || {};
                  const paid = !!row.payment || card.cyclePaid;
                  return (
                    <tr key={card.id}>
                      <td><strong>{card.name}</strong></td>
                      <td>{row.billingLabel}</td>
                      <td>{formatDate(cycle.statementDate)}</td>
                      <td>{row.statementDays == null ? <span className="muted">—</span> : row.statementGenerated ? <span className="pill pill-ok" title={row.statementDays === 0 ? "Generated today" : `Generated ${-row.statementDays} days ago`}>Yes</span> : <span className="pill pill-muted" title={`Generates in ${row.statementDays} days`}>No</span>}</td>
                      <td>{formatDate(cycle.dueDate)}</td>
                      <td><span className={"pill " + row.statusPill}>{row.statusLabel}</span></td>
                      <PersonalActions
                        extra={!paid ? <><button className="btn btn-ok btn-sm" onClick={() => onPay(card.id)}>Mark paid</button><button className="btn btn-ghost btn-sm" onClick={() => onNoDue(card.id)}>No dues</button></> : null}
                        onEdit={() => onEdit(card)}
                        onDelete={() => onDelete(card)}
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

import { formatDate, money } from "../personalFormat";
import PersonalActions, { EmptyTable } from "./PersonalActions";

export default function PersonalPurchasesView({ rows, onAdd, onEdit, onDelete, onReturn, onRefund, onExpense, onUndo, currency }) {
  return (
    <section className="view active">
      <div className="page-header">
        <div><h1>Purchases</h1><p>Bigger buys, gadgets, and one-off spends</p></div>
        <button className="btn btn-primary" onClick={onAdd}>+ Add Purchase</button>
      </div>
      <div className="card">
        <EmptyTable empty="No purchases logged yet">
          {(rows || []).length ? (
            <table>
              <thead><tr><th>Date</th><th>Item</th><th>Amount</th><th>Warranty</th><th>Return</th><th></th></tr></thead>
              <tbody>
                {rows.map((row) => {
                  const purchase = row.purchase;
                  const kept = !purchase.returnStatus || purchase.returnStatus === "kept";
                  return (
                    <tr key={purchase.id}>
                      <td>{formatDate(purchase.date)}</td>
                      <td><strong>{purchase.title}</strong></td>
                      <td className="amount">{money(purchase.amount, currency)}</td>
                      <td>{row.warranty ? <><span className={"pill " + row.warranty.pill}>{row.warranty.label}</span><div className="muted">till {formatDate(purchase.warrantyUntil)}</div></> : <span className="muted">No warranty</span>}</td>
                      <td>{row.returnStatus ? <span className={"pill " + row.returnStatus.pill}>{row.returnStatus.label}</span> : <span className="muted">—</span>}</td>
                      <PersonalActions
                        extra={
                          <>
                            {kept ? <button className="btn btn-ghost btn-sm" onClick={() => onReturn(purchase)}>Returned?</button> : null}
                            {purchase.returnStatus === "pending" ? <button className="btn btn-ok btn-sm" onClick={() => onRefund(purchase)}>Mark refunded</button> : null}
                            {row.hasExpense ? <button className="btn btn-ghost btn-sm" onClick={() => onUndo(row)}>Undo</button> : <button className="btn btn-ok btn-sm" onClick={() => onExpense(row)}>Expense</button>}
                          </>
                        }
                        onEdit={() => onEdit(purchase)}
                        onDelete={() => onDelete(purchase)}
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

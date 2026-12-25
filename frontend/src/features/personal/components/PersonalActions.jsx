export default function PersonalActions({ extra, onEdit, onDelete }) {
  return (
    <td>
      <div className="actions">
        {extra}
        <button type="button" className="icon-btn" title="Edit" onClick={onEdit}>✎</button>
        <button type="button" className="icon-btn danger" title="Delete" onClick={onDelete}>×</button>
      </div>
    </td>
  );
}

export function EmptyTable({ children, empty }) {
  return children || <div className="empty">{empty}</div>;
}

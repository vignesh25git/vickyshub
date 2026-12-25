export function Field({ label, children }) {
  return <div className="form-group"><label>{label}</label>{children}</div>;
}

export function DateField({ value, onChange, readOnly }) {
  return <input type="date" value={value || ""} readOnly={readOnly} onChange={(e) => onChange(e.target.value)} />;
}

export function TextField({ value, onChange, placeholder, type }) {
  return <input type={type || "text"} value={value ?? ""} placeholder={placeholder} onChange={(e) => onChange(e.target.value)} />;
}

export function AreaField({ value, onChange }) {
  return <textarea value={value || ""} onChange={(e) => onChange(e.target.value)} />;
}

export function SelectField({ value, onChange, options }) {
  return (
    <select value={value || ""} onChange={(e) => onChange(e.target.value)}>
      {options.map((option) => {
        const id = typeof option === "string" ? option : option.id;
        const label = typeof option === "string" ? option : option.label;
        return <option key={id} value={id}>{label}</option>;
      })}
    </select>
  );
}

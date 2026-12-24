import { useEffect, useState } from "react";
import { api } from "../api";

const emptyForm = {
  fullName: "",
  username: "",
  email: "",
  password: "",
  role: "USER",
  status: "ACTIVE",
};

export default function UsersPage() {
  const [users, setUsers] = useState([]);
  const [error, setError] = useState("");
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [open, setOpen] = useState(false);

  function load() {
    api.users().then(setUsers).catch((err) => setError(err.message));
  }

  useEffect(() => {
    load();
  }, []);

  function startCreate() {
    setEditing(null);
    setForm(emptyForm);
    setOpen(true);
    setError("");
  }

  function startEdit(user) {
    setEditing(user);
    setForm({
      fullName: user.fullName,
      username: user.username,
      email: user.email || "",
      password: "",
      role: user.role,
      status: user.status,
    });
    setOpen(true);
    setError("");
  }

  async function save(event) {
    event.preventDefault();
    const payload = {
      ...form,
      password: form.password || null,
    };
    try {
      if (editing) {
        await api.updateUser(editing.id, payload);
      } else {
        await api.createUser(payload);
      }
      setOpen(false);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function remove(user) {
    if (!window.confirm(`Delete ${user.username}?`)) return;
    try {
      await api.deleteUser(user.id);
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section className="plain-page">
      <div className="pagehead">
        <div>
          <h2>User Management</h2>
          <p>Create, manage and control user access to Vickyshub.</p>
        </div>
        <button className="add" type="button" onClick={startCreate}>+ Add User</button>
      </div>
      {error && !open && <p className="error">{error}</p>}
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>#</th><th>Username</th><th>Full Name</th><th>Email</th><th>Role</th><th>Status</th><th>Created On</th><th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.map((user, index) => (
              <tr key={user.id}>
                <td>{index + 1}</td>
                <td>{user.username}</td>
                <td>{user.fullName}</td>
                <td>{user.email || "—"}</td>
                <td><span className={`tagrole ${user.role === "ADMIN" ? "admin" : "user"}`}>{user.role === "ADMIN" ? "Admin" : "User"}</span></td>
                <td><span className={`status ${user.status === "ACTIVE" ? "on" : "off"}`}>{user.status === "ACTIVE" ? "Active" : "Inactive"}</span></td>
                <td>{new Date(user.createdAt).toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" })}</td>
                <td className="acts">
                  <button type="button" onClick={() => startEdit(user)}>Edit</button>
                  <button type="button" onClick={() => remove(user)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {open && (
        <div className="modal-back">
          <form className="modal" onSubmit={save}>
            <h3>{editing ? "Edit User" : "Add User"}</h3>
            {error && <p className="error">{error}</p>}
            <label>Full name<input className="field" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required /></label>
            <label>Username<input className="field" value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} required /></label>
            <label>Email<input className="field" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
            <label>{editing ? "New password (optional)" : "Password"}<input className="field" type="password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required={!editing} /></label>
            <label>Role
              <select className="field" value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
                <option value="USER">User</option>
                <option value="ADMIN">Admin</option>
              </select>
            </label>
            <label>Status
              <select className="field" value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
                <option value="ACTIVE">Active</option>
                <option value="INACTIVE">Inactive</option>
              </select>
            </label>
            <div className="actions">
              <button type="button" onClick={() => setOpen(false)}>Cancel</button>
              <button className="save" type="submit">Save</button>
            </div>
          </form>
        </div>
      )}
    </section>
  );
}

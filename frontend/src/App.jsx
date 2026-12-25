import { useEffect, useState } from "react";
import { Navigate, Route, Routes } from "react-router-dom";
import { api } from "./api";
import { useEnvironment } from "./EnvBadge";
import LoginPage from "./pages/LoginPage";
import Shell from "./pages/Shell";
import HomePage from "./pages/HomePage";
import UsersPage from "./pages/UsersPage";
import PlaceholderPage from "./pages/PlaceholderPage";
import BackupPage from "./pages/BackupPage";
import GroceryPage from "./features/grocery/pages/GroceryPage";
import LeavePage from "./features/leave/pages/LeavePage";
import HealthPage from "./features/health/pages/HealthPage";
import PersonalPage from "./features/personal/pages/PersonalPage";
import TaxPage from "./features/tax/pages/TaxPage";

export default function App() {
  const [user, setUser] = useState(null);
  const [ready, setReady] = useState(false);
  const env = useEnvironment();

  useEffect(() => {
    api.me()
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setReady(true));
  }, []);

  if (!ready) {
    return <div className="splash">Vickyshub</div>;
  }

  return (
    <Routes>
      <Route
        path="/login"
        element={user ? <Navigate to="/" replace /> : <LoginPage onLogin={setUser} env={env} />}
      />
      <Route
        path="/grocery"
        element={user ? <GroceryPage env={env} /> : <Navigate to="/login" replace />}
      />
      <Route path="/grocery/index.html" element={<Navigate to="/grocery" replace />} />
      <Route
        path="/leave"
        element={user ? <LeavePage env={env} /> : <Navigate to="/login" replace />}
      />
      <Route path="/leave/index.html" element={<Navigate to="/leave" replace />} />
      <Route
        path="/health"
        element={user ? <HealthPage env={env} /> : <Navigate to="/login" replace />}
      />
      <Route path="/health/index.html" element={<Navigate to="/health" replace />} />
      <Route
        path="/personal"
        element={user ? <PersonalPage env={env} /> : <Navigate to="/login" replace />}
      />
      <Route path="/personal/index.html" element={<Navigate to="/personal" replace />} />
      <Route
        path="/tax"
        element={user ? <TaxPage env={env} /> : <Navigate to="/login" replace />}
      />
      <Route path="/tax/index.html" element={<Navigate to="/tax" replace />} />
      <Route
        path="/"
        element={user ? <Shell user={user} env={env} onLogout={() => setUser(null)} /> : <Navigate to="/login" replace />}
      >
        <Route index element={<HomePage user={user} />} />
        <Route path="trackers" element={<HomePage user={user} title="My Trackers" />} />
        <Route
          path="users"
          element={user?.role === "ADMIN" ? <UsersPage /> : <Navigate to="/" replace />}
        />
        <Route path="reports" element={<PlaceholderPage title="Reports" copy="Reports will use each person's own tracker records." />} />
        <Route path="settings" element={<PlaceholderPage title="Settings" copy="Password and display settings will live here." />} />
        <Route path="backup" element={<BackupPage />} />
        <Route path="about" element={<PlaceholderPage title="About" copy="Vickyshub is the one place for Personal, Mother's Health, Tax, Grocery, and Leave." />} />
        <Route path="trackers/:id" element={<PlaceholderPage title="Tracker" copy="Open this tracker from Home or My Trackers." />} />
      </Route>
      <Route path="*" element={<Navigate to={user ? "/" : "/login"} replace />} />
    </Routes>
  );
}

import { createContext, useContext, useState } from "react";
import { Routes, Route, Navigate, NavLink, Outlet, useNavigate } from "react-router-dom";
import Login from "./pages/Login.jsx";
import Dashboard from "./pages/Dashboard.jsx";
import Transfer from "./pages/Transfer.jsx";
import History from "./pages/History.jsx";
import Admin from "./pages/Admin.jsx";

const AuthCtx = createContext(null);
export const useAuth = () => useContext(AuthCtx);

function Shell() {
  const { user, logout } = useAuth();
  const nav = useNavigate();
  if (!user) return <Navigate to="/login" replace />;
  return (
    <div className="shell">
      <aside className="side">
        <div className="brand">SmartBank</div>
        <nav>
          <NavLink to="/" end>Accounts</NavLink>
          <NavLink to="/transfer">Send money</NavLink>
          <NavLink to="/history">Transactions</NavLink>
          {user.role === "ADMIN" && <NavLink to="/admin">Admin dashboard</NavLink>}
        </nav>
        <div className="who">
          <span>{user.fullName}</span>
          <button className="link" onClick={() => { logout(); nav("/login"); }}>Sign out</button>
        </div>
      </aside>
      <main className="main"><Outlet /></main>
    </div>
  );
}

function AdminOnly({ children }) {
  const { user } = useAuth();
  return user?.role === "ADMIN" ? children : <Navigate to="/" replace />;
}

export default function App() {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem("user") || "null"));
  const login = ({ token, user }) => {
    localStorage.setItem("token", token); localStorage.setItem("user", JSON.stringify(user)); setUser(user);
  };
  const logout = () => { localStorage.clear(); setUser(null); };

  return (
    <AuthCtx.Provider value={{ user, login, logout }}>
      <Routes>
        <Route path="/login" element={user ? <Navigate to="/" replace /> : <Login />} />
        <Route element={<Shell />}>
          <Route path="/" element={<Dashboard />} />
          <Route path="/transfer" element={<Transfer />} />
          <Route path="/history" element={<History />} />
          <Route path="/admin" element={<AdminOnly><Admin /></AdminOnly>} />
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AuthCtx.Provider>
  );
}

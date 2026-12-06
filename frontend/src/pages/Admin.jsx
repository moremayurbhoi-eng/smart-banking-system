import { useEffect, useState } from "react";
import { api, money, when } from "../api.js";
import { StatusTag } from "./History.jsx";

const TABS = [["risk", "Fraud alerts"], ["tx", "All transactions"], ["users", "Customers"], ["accts", "Accounts"]];

export default function Admin() {
  const [tab, setTab] = useState("risk");
  const [stats, setStats] = useState(null);
  const [rows, setRows] = useState(null);
  const [err, setErr] = useState("");

  const loadStats = () => api("/admin/stats").then(setStats).catch((e) => setErr(e.message));
  const loadRows = () => {
    setRows(null);
    const path = { risk: "/admin/transactions?riskOnly=true", tx: "/admin/transactions", users: "/admin/users", accts: "/admin/accounts" }[tab];
    api(path).then(setRows).catch((e) => setErr(e.message));
  };
  useEffect(() => { loadStats(); }, []);
  useEffect(loadRows, [tab]);

  const act = (path, body) => api(path, { method: "POST", body }).then(() => { loadRows(); loadStats(); }).catch((e) => setErr(e.message));

  const tiles = stats && [
    ["Customers", stats.users], ["Accounts", stats.accounts], ["Funds held", money(stats.totalBalance)],
    ["Transfer volume", money(stats.transferVolume)], ["Under review", stats.flagged, stats.flagged > 0 && "warn"], ["Blocked", stats.blocked, stats.blocked > 0 && "danger"],
  ];

  return (
    <>
      <header className="page-head"><h1>Admin dashboard</h1></header>
      {err && <p className="msg err" role="alert">{err}</p>}
      <div className="tiles">
        {tiles?.map(([k, v, c]) => <div key={k} className={"tile " + (c || "")}><div className="muted small">{k}</div><div className="tile-v">{v}</div></div>)}
      </div>
      <div className="tabs" role="tablist">
        {TABS.map(([k, l]) => <button key={k} role="tab" aria-selected={tab === k} className={tab === k ? "on" : ""} onClick={() => setTab(k)}>{l}</button>)}
      </div>
      {!rows ? <p className="muted">Loading</p> : rows.length === 0 ? <p className="muted">{tab === "risk" ? "No flagged or blocked transfers. Alerts will appear here." : "Nothing to show yet."}</p> : (
        <div className="table-wrap"><table>
          {(tab === "risk" || tab === "tx") && <>
            <thead><tr><th>Date</th><th>From</th><th>To</th><th className="r">Amount</th><th>Status</th><th>Risk</th><th></th></tr></thead>
            <tbody>{rows.map((t) => (
              <tr key={t.id}>
                <td>{when(t.createdAt)}</td><td>{t.fromAccount}</td><td>{t.toAccount}</td><td className="r">{money(t.amount)}</td>
                <td><StatusTag s={t.status} /></td>
                <td><strong>{t.fraudScore}</strong>{t.fraudReason && <div className="muted small">{t.fraudReason}</div>}</td>
                <td>{t.status !== "COMPLETED" && (t.reviewed ? <span className="muted small">Reviewed</span> :
                  <button className="btn ghost small" onClick={() => act(`/admin/transactions/${t.id}/review`)}>Mark reviewed</button>)}</td>
              </tr>))}</tbody></>}
          {tab === "users" && <>
            <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Joined</th><th></th></tr></thead>
            <tbody>{rows.map((u) => (
              <tr key={u.id}><td>{u.fullName}</td><td>{u.email}</td><td>{u.role}</td><td>{when(u.createdAt)}</td>
                <td>{u.role !== "ADMIN" && <button className="btn ghost small" onClick={() => act(`/admin/users/${u.id}/toggle`)}>{u.enabled ? "Disable" : "Enable"}</button>}</td></tr>))}</tbody></>}
          {tab === "accts" && <>
            <thead><tr><th>Account</th><th>Owner</th><th>Type</th><th className="r">Balance</th><th>Status</th><th></th></tr></thead>
            <tbody>{rows.map((a) => (
              <tr key={a.id}><td>{a.accountNumber}</td><td>{a.user?.fullName}</td><td>{a.type}</td><td className="r">{money(a.balance)}</td>
                <td><span className={"tag " + (a.status === "ACTIVE" ? "ok" : "danger")}>{a.status === "ACTIVE" ? "Active" : "Frozen"}</span></td>
                <td><button className="btn ghost small" onClick={() => act(`/admin/accounts/${a.id}/status`, { status: a.status === "ACTIVE" ? "FROZEN" : "ACTIVE" })}>
                  {a.status === "ACTIVE" ? "Freeze" : "Unfreeze"}</button></td></tr>))}</tbody></>}
        </table></div>
      )}
    </>
  );
}

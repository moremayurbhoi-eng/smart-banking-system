import { useEffect, useMemo, useState } from "react";
import { api, money, when } from "../api.js";

export const StatusTag = ({ s }) => {
  const cls = s === "COMPLETED" ? "ok" : s === "FLAGGED" ? "warn" : "danger";
  return <span className={"tag " + cls}>{s === "COMPLETED" ? "Completed" : s === "FLAGGED" ? "Under review" : "Blocked"}</span>;
};

export default function History() {
  const [rows, setRows] = useState(null);
  const [mine, setMine] = useState([]);
  const [q, setQ] = useState("");
  const [type, setType] = useState("ALL");
  const [err, setErr] = useState("");

  useEffect(() => {
    Promise.all([api("/transactions"), api("/accounts")])
      .then(([t, a]) => { setRows(t); setMine(a.map((x) => x.accountNumber)); })
      .catch((e) => setErr(e.message));
  }, []);

  const shown = useMemo(() => (rows || []).filter((t) => {
    const out = mine.includes(t.fromAccount);
    if (type === "IN" && out) return false;
    if (type === "OUT" && !out) return false;
    const hay = `${t.fromAccount} ${t.toAccount} ${t.note || ""}`.toLowerCase();
    return hay.includes(q.toLowerCase());
  }), [rows, mine, q, type]);

  return (
    <>
      <header className="page-head"><h1>Transactions</h1></header>
      <div className="row">
        <input className="search" placeholder="Search by account or note" value={q} onChange={(e) => setQ(e.target.value)} aria-label="Search transactions" />
        <select value={type} onChange={(e) => setType(e.target.value)} aria-label="Direction">
          <option value="ALL">All</option><option value="IN">Money in</option><option value="OUT">Money out</option>
        </select>
      </div>
      {err && <p className="msg err">{err}</p>}
      {!rows ? <p className="muted">Loading transactions</p> : shown.length === 0 ? (
        <p className="muted">No transactions match. Send or add money to see activity here.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Date</th><th>Details</th><th>Status</th><th className="r">Amount</th></tr></thead>
            <tbody>
              {shown.map((t) => {
                const out = mine.includes(t.fromAccount);
                return (
                  <tr key={t.id}>
                    <td>{when(t.createdAt)}</td>
                    <td>{t.type === "DEPOSIT" ? "Cash deposit" : out ? `To ${t.toAccount}` : `From ${t.fromAccount}`}
                      {t.note && t.type !== "DEPOSIT" && <div className="muted small">{t.note}</div>}</td>
                    <td><StatusTag s={t.status} /></td>
                    <td className={"r amt " + (t.status === "BLOCKED" ? "struck" : out ? "out" : "in")}>{out ? "-" : "+"}{money(t.amount)}</td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}

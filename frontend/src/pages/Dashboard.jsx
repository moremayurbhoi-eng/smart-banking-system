import { useEffect, useState } from "react";
import { api, money } from "../api.js";

export default function Dashboard() {
  const [accts, setAccts] = useState(null);
  const [err, setErr] = useState("");
  const [ok, setOk] = useState("");
  const [dep, setDep] = useState({ id: null, amount: "" });

  const load = () => api("/accounts").then(setAccts).catch((e) => setErr(e.message));
  useEffect(() => { load(); }, []);

  async function open(type) {
    setErr(""); setOk("");
    try { await api("/accounts", { method: "POST", body: { type } }); setOk(`New ${type.toLowerCase()} account opened.`); load(); }
    catch (e) { setErr(e.message); }
  }
  async function deposit(e) {
    e.preventDefault(); setErr(""); setOk("");
    try {
      await api(`/accounts/${dep.id}/deposit`, { method: "POST", body: { amount: Number(dep.amount) } });
      setOk(`${money(dep.amount)} deposited.`); setDep({ id: null, amount: "" }); load();
    } catch (e) { setErr(e.message); }
  }

  const total = (accts || []).reduce((s, a) => s + Number(a.balance), 0);

  return (
    <>
      <header className="page-head">
        <div><h1>Accounts</h1>{accts && <p className="muted">Total across accounts</p>}</div>
        {accts && <div className="big">{money(total)}</div>}
      </header>
      {err && <p className="msg err" role="alert">{err}</p>}
      {ok && <p className="msg ok" role="status">{ok}</p>}

      {!accts ? <p className="muted">Loading accounts</p> : (
        <div className="ledger">
          {accts.map((a) => (
            <article key={a.id} className={"acct" + (a.status === "FROZEN" ? " frozen" : "")}>
              <div className="acct-top">
                <span>{a.type === "SAVINGS" ? "Savings" : "Current"}</span>
                {a.status === "FROZEN" && <span className="tag danger">Frozen</span>}
              </div>
              <div className="num">{a.accountNumber}</div>
              <div className="bal">{money(a.balance)}</div>
              {dep.id === a.id ? (
                <form className="inline" onSubmit={deposit}>
                  <input type="number" min="1" step="0.01" placeholder="Amount" value={dep.amount} autoFocus
                    onChange={(e) => setDep({ ...dep, amount: e.target.value })} required aria-label="Deposit amount" />
                  <button className="btn small">Deposit</button>
                  <button type="button" className="link" onClick={() => setDep({ id: null, amount: "" })}>Cancel</button>
                </form>
              ) : (
                <button className="btn ghost small" disabled={a.status === "FROZEN"} onClick={() => setDep({ id: a.id, amount: "" })}>Add money</button>
              )}
            </article>
          ))}
        </div>
      )}
      <div className="row">
        <button className="btn ghost" onClick={() => open("SAVINGS")}>Open savings account</button>
        <button className="btn ghost" onClick={() => open("CURRENT")}>Open current account</button>
      </div>
    </>
  );
}

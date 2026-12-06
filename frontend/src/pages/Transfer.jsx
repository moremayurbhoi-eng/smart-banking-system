import { useEffect, useState } from "react";
import { api, money } from "../api.js";

export default function Transfer() {
  const [accts, setAccts] = useState([]);
  const [f, setF] = useState({ fromAccount: "", toAccount: "", amount: "", note: "" });
  const [err, setErr] = useState("");
  const [res, setRes] = useState(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    api("/accounts").then((a) => { setAccts(a); if (a[0]) setF((p) => ({ ...p, fromAccount: a[0].accountNumber })); }).catch((e) => setErr(e.message));
  }, []);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const from = accts.find((a) => a.accountNumber === f.fromAccount);

  async function submit(e) {
    e.preventDefault(); setErr(""); setRes(null); setBusy(true);
    try {
      const t = await api("/transfers", { method: "POST", body: { ...f, toAccount: f.toAccount.trim(), amount: Number(f.amount) } });
      setRes(t);
      if (t.status !== "BLOCKED") setF({ ...f, toAccount: "", amount: "", note: "" });
      api("/accounts").then(setAccts);
    } catch (x) { setErr(x.message); }
    finally { setBusy(false); }
  }

  return (
    <>
      <header className="page-head"><h1>Send money</h1></header>
      <form className="card form" onSubmit={submit}>
        <label>From
          <select value={f.fromAccount} onChange={set("fromAccount")} required>
            {accts.map((a) => <option key={a.id} value={a.accountNumber} disabled={a.status === "FROZEN"}>
              {a.accountNumber} ({money(a.balance)}){a.status === "FROZEN" ? " - frozen" : ""}
            </option>)}
          </select>
        </label>
        {from && <p className="muted hint">Available: {money(from.balance)}</p>}
        <label>Recipient account number<input value={f.toAccount} onChange={set("toAccount")} placeholder="SB0123456789" required /></label>
        <label>Amount (INR)<input type="number" min="1" step="0.01" value={f.amount} onChange={set("amount")} required /></label>
        <label>Note (optional)<input value={f.note} onChange={set("note")} maxLength={140} /></label>
        {err && <p className="msg err" role="alert">{err}</p>}
        {res?.status === "COMPLETED" && <p className="msg ok" role="status">Sent {money(res.amount)} to {res.toAccount}.</p>}
        {res?.status === "FLAGGED" && <p className="msg warn" role="status">Sent {money(res.amount)} to {res.toAccount}. It looked unusual, so our team will review it.</p>}
        {res?.status === "BLOCKED" && <p className="msg err" role="alert">We stopped this transfer and your money has not moved. Check the details, or contact support if the payment is genuine.</p>}
        <button className="btn" disabled={busy || !accts.length}>{busy ? "Sending" : "Send money"}</button>
      </form>
    </>
  );
}

import { useEffect, useState, type FormEvent } from 'react';
import { api } from '../api';
import type { Customer, Payment } from '../types';

export default function CollectPage() {
  const [payments, setPayments] = useState<Payment[]>([]);
  const [customers, setCustomers] = useState<Customer[]>([]);
  const [customerId, setCustomerId] = useState('');
  const [amount, setAmount] = useState('2500');
  const [merchant, setMerchant] = useState('Demo Cafe');
  const [otp, setOtp] = useState('123456');
  const [activeRef, setActiveRef] = useState('');
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  async function load() {
    const [p, c] = await Promise.all([api.payments(), api.customers()]);
    setPayments(p);
    setCustomers(c);
    if (!customerId && c[0]) setCustomerId(String(c[0].id));
  }

  useEffect(() => {
    load().catch((e) => setError(e.message));
  }, []);

  async function create(e: FormEvent) {
    e.preventDefault();
    setError('');
    try {
      const pay = await api.createPayment(Number(customerId), Math.round(Number(amount) * 100), merchant);
      setActiveRef(pay.paymentRef);
      setMessage(`Payment ${pay.paymentRef} waiting for OTP`);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Create failed');
    }
  }

  async function verify(e: FormEvent) {
    e.preventDefault();
    setError('');
    try {
      await api.verifyPayment(activeRef, otp);
      setMessage('OTP OK — ready to confirm');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'OTP failed');
    }
  }

  async function confirm() {
    setError('');
    try {
      const pay = await api.confirmPayment(activeRef);
      setMessage(`${pay.paymentRef} SUCCEEDED · settlement ${pay.settlementStatus}`);
      setActiveRef('');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Confirm failed');
    }
  }

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Pay with EXNG</p>
          <h1>Collect</h1>
        </div>
      </header>
      {message && <p className="ok-text">{message}</p>}
      {error && <p className="err">{error}</p>}
      <section className="grid-2">
        <form className="panel form" onSubmit={create}>
          <h2>Create payment</h2>
          <label>
            Customer
            <select value={customerId} onChange={(e) => setCustomerId(e.target.value)}>
              {customers.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.firstName} {c.lastName} · {c.exngDisplay}
                </option>
              ))}
            </select>
          </label>
          <label>
            Amount (naira)
            <input value={amount} onChange={(e) => setAmount(e.target.value)} />
          </label>
          <label>
            Merchant
            <input value={merchant} onChange={(e) => setMerchant(e.target.value)} />
          </label>
          <button type="submit">Create</button>
        </form>
        <form className="panel form" onSubmit={verify}>
          <h2>Verify + confirm</h2>
          <label>
            Payment ref
            <input value={activeRef} onChange={(e) => setActiveRef(e.target.value)} placeholder="COL-…" />
          </label>
          <label>
            OTP
            <input value={otp} onChange={(e) => setOtp(e.target.value)} />
          </label>
          <div className="actions">
            <button type="submit">Verify OTP</button>
            <button type="button" className="ghost" onClick={confirm}>
              Confirm debit
            </button>
          </div>
          <p className="fine">Demo collect OTP is fixed for the walkthrough.</p>
        </form>
      </section>
      <div className="panel">
        <h2>Payments</h2>
        <table>
          <thead>
            <tr>
              <th>Ref</th>
              <th>Customer</th>
              <th>Amount</th>
              <th>Status</th>
              <th>Settlement</th>
            </tr>
          </thead>
          <tbody>
            {payments.map((p) => (
              <tr key={p.id}>
                <td>{p.paymentRef}</td>
                <td>{p.customerName}</td>
                <td>{p.amountDisplay}</td>
                <td>{p.status}</td>
                <td>{p.settlementStatus || '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

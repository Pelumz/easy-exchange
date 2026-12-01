import { useEffect, useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api';
import type { Card, Customer, Ledger } from '../types';

export default function CustomerDetail() {
  const { id } = useParams();
  const customerId = Number(id);
  const [customer, setCustomer] = useState<Customer | null>(null);
  const [cards, setCards] = useState<Card[]>([]);
  const [ledger, setLedger] = useState<Ledger[]>([]);
  const [amount, setAmount] = useState('10000');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [reveal, setReveal] = useState<{ pan: string; cvv: string; expiry: string } | null>(null);

  async function load() {
    const [c, cardRows, led] = await Promise.all([
      api.customer(customerId),
      api.customerCards(customerId),
      api.ledger(customerId),
    ]);
    setCustomer(c);
    setCards(cardRows);
    setLedger(led);
  }

  useEffect(() => {
    load().catch((e) => setError(e.message));
  }, [customerId]);

  async function fund(e: FormEvent) {
    e.preventDefault();
    setError('');
    try {
      await api.fund(customerId, Math.round(Number(amount) * 100), 'Demo fund');
      setMessage(`Funded ₦${amount}`);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Fund failed');
    }
  }

  async function requestCard() {
    setError('');
    setMessage('');
    try {
      await api.requestCard(customerId);
      setMessage('Card issued');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Card request failed');
    }
  }

  async function onReveal(cardId: number) {
    setError('');
    try {
      const r = await api.reveal(cardId);
      setReveal({ pan: r.pan, cvv: r.cvv, expiry: r.expiry });
      setMessage('CVV shown once, then destroyed');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Reveal failed');
    }
  }

  if (!customer) return <p className="muted">Loading customer…</p>;

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <Link to="/customers" className="eyebrow">
            ← Customers
          </Link>
          <h1>
            {customer.firstName} {customer.lastName}
          </h1>
          <p className="muted">
            {customer.qxUid} · {customer.phone} · EXNG {customer.exngDisplay}
          </p>
        </div>
        <button type="button" onClick={requestCard}>
          Request card
        </button>
      </header>
      {message && <p className="ok-text">{message}</p>}
      {error && <p className="err">{error}</p>}
      {reveal && (
        <div className="reveal">
          <strong>{reveal.pan}</strong>
          <span>Exp {reveal.expiry}</span>
          <span>CVV {reveal.cvv}</span>
        </div>
      )}
      <section className="grid-2">
        <form className="panel form" onSubmit={fund}>
          <h2>Fund EXNG</h2>
          <label>
            Amount (naira)
            <input value={amount} onChange={(e) => setAmount(e.target.value)} />
          </label>
          <button type="submit">Mint / fund</button>
          <p className="fine">BVN on file: {customer.bvnOnFile ? `Yes ···${customer.bvnLast4}` : 'No'}</p>
        </form>
        <div className="panel">
          <h2>Cards</h2>
          <ul className="rows">
            {cards.map((c) => (
              <li key={c.id}>
                <span>
                  {c.brand} ···{c.last4} · {c.status}
                  {c.frozen ? ' · FROZEN' : ''}
                </span>
                {c.cvvAvailable ? (
                  <button type="button" className="linkish" onClick={() => onReveal(c.id)}>
                    Reveal
                  </button>
                ) : (
                  <em>CVV gone</em>
                )}
              </li>
            ))}
            {!cards.length && <li className="muted">No cards yet</li>}
          </ul>
        </div>
      </section>
      <div className="panel">
        <h2>Ledger</h2>
        <ul className="rows">
          {ledger.map((l) => (
            <li key={l.id}>
              <span>
                {l.purpose} · {l.journalRef}
              </span>
              <em>
                {l.direction === 'DEBIT' ? '−' : '+'}
                {l.amountDisplay}
              </em>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}

import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';
import type { Card } from '../types';

export default function CardsPage() {
  const [rows, setRows] = useState<Card[]>([]);
  const [error, setError] = useState('');
  const [note, setNote] = useState('');

  async function load() {
    setRows(await api.cards());
  }

  useEffect(() => {
    load().catch((e) => setError(e.message));
  }, []);

  async function spend(card: Card) {
    setError('');
    try {
      const res = await api.spendAuth(card.id, 500_00);
      setNote(
        res.reason === 'OK'
          ? `Authorized ${res.authorizedDisplay}; debited ${res.debitedDisplay} EXNG`
          : `Blocked: ${res.reason}`,
      );
      await load();
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Spend failed');
    }
  }

  async function toggleFreeze(card: Card) {
    await api.freeze(card.id, !card.frozen);
    await load();
  }

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Issuer desk</p>
          <h1>Cards</h1>
        </div>
      </header>
      {note && <p className="ok-text">{note}</p>}
      {error && <p className="err">{error}</p>}
      <div className="panel">
        <table>
          <thead>
            <tr>
              <th>Card</th>
              <th>Customer</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {rows.map((c) => (
              <tr key={c.id}>
                <td>
                  <strong>
                    {c.brand} ···{c.last4}
                  </strong>
                  <div className="muted">{c.requestRef}</div>
                </td>
                <td>
                  <Link to={`/customers/${c.customerId}`}>{c.customerName}</Link>
                </td>
                <td>
                  {c.status}
                  {c.frozen ? ' · FROZEN' : ''}
                </td>
                <td className="actions">
                  <button type="button" className="ghost" onClick={() => toggleFreeze(c)}>
                    {c.frozen ? 'Unfreeze' : 'Freeze'}
                  </button>
                  <button type="button" onClick={() => spend(c)}>
                    Auth ₦500
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

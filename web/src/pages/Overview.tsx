import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';
import type { Dashboard } from '../types';

export default function Overview() {
  const [data, setData] = useState<Dashboard | null>(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.dashboard().then(setData).catch((e) => setError(e.message));
  }, []);

  if (error) return <p className="err">{error}</p>;
  if (!data) return <p className="muted">Loading overview…</p>;

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Production demo desk</p>
          <h1>Overview</h1>
        </div>
        <div className={`pill ${data.backing.status === 'OK' ? 'ok' : 'warn'}`}>
          Backing {data.backing.status}
        </div>
      </header>

      <section className="metrics">
        <article>
          <span>Customers</span>
          <strong>{data.customers}</strong>
        </article>
        <article>
          <span>Active cards</span>
          <strong>{data.activeCards}</strong>
        </article>
        <article>
          <span>Collect volume</span>
          <strong>{data.collectVolumeDisplay}</strong>
        </article>
        <article>
          <span>EXNG liability</span>
          <strong>{data.exngLiabilityDisplay}</strong>
        </article>
      </section>

      <section className="grid-2">
        <div className="panel">
          <div className="panel-head">
            <h2>Partner checks</h2>
            <Link to="/partners">Open</Link>
          </div>
          <ul className="rows">
            {data.partners.map((p) => (
              <li key={p.code}>
                <span>{p.label}</span>
                <em className={p.status.toLowerCase()}>{p.status}</em>
              </li>
            ))}
          </ul>
        </div>
        <div className="panel">
          <div className="panel-head">
            <h2>Recent ledger</h2>
          </div>
          <ul className="rows">
            {data.recentLedger.slice(0, 8).map((l) => (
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
      </section>
    </div>
  );
}

import { useEffect, useState } from 'react';
import { api } from '../api';
import type { Backing } from '../types';

export default function BackingPage() {
  const [data, setData] = useState<Backing | null>(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api.backing().then(setData).catch((e) => setError(e.message));
  }, []);

  if (error) return <p className="err">{error}</p>;
  if (!data) return <p className="muted">Loading backing…</p>;

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Treasury</p>
          <h1>Backing & float</h1>
        </div>
        <div className={`pill ${data.status === 'OK' ? 'ok' : 'warn'}`}>{data.status}</div>
      </header>
      <section className="metrics">
        <article>
          <span>EXNG liability</span>
          <strong>{data.exngLiabilityDisplay}</strong>
        </article>
        <article>
          <span>Naira held (merchant)</span>
          <strong>{data.nairaHeldDisplay}</strong>
        </article>
        <article>
          <span>Variance</span>
          <strong>{data.varianceDisplay}</strong>
        </article>
      </section>
      <div className="panel">
        <p>
          EasyExchange keeps one merchant naira pool against total EXNG liability. Variance {data.status === 'OK'
            ? 'is zero — demo seed matched held naira to liability.'
            : 'is not zero — investigate mint vs merchant account.'}
        </p>
      </div>
    </div>
  );
}

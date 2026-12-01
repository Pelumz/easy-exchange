import { useEffect, useState } from 'react';
import { api } from '../api';
import type { Partner } from '../types';

export default function PartnersPage() {
  const [rows, setRows] = useState<Partner[]>([]);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function load() {
    setRows(await api.partners());
  }

  useEffect(() => {
    load().catch((e) => setError(e.message));
  }, []);

  async function run() {
    setBusy(true);
    setError('');
    try {
      setRows(await api.runPartners());
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Run failed');
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Integration health</p>
          <h1>Partners</h1>
        </div>
        <button type="button" onClick={run} disabled={busy}>
          {busy ? 'Running…' : 'Run partner tests'}
        </button>
      </header>
      {error && <p className="err">{error}</p>}
      <div className="panel">
        <ul className="rows">
          {rows.map((p) => (
            <li key={p.code}>
              <span>
                <strong>{p.label}</strong>
                <div className="muted">{p.detail}</div>
              </span>
              <em className={p.status.toLowerCase()}>{p.status}</em>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}

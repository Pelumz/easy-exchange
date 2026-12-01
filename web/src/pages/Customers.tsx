import { useEffect, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';
import type { Customer } from '../types';

export default function CustomersPage() {
  const [rows, setRows] = useState<Customer[]>([]);
  const [error, setError] = useState('');
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [phone, setPhone] = useState('');
  const [bvnOnFile, setBvnOnFile] = useState(true);

  async function load() {
    try {
      setRows(await api.customers());
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed');
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function onCreate(e: FormEvent) {
    e.preventDefault();
    setError('');
    try {
      await api.createCustomer({ firstName, lastName, phone, bvnOnFile });
      setFirstName('');
      setLastName('');
      setPhone('');
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Create failed');
    }
  }

  return (
    <div className="page">
      <header className="page-head">
        <div>
          <p className="eyebrow">Directory</p>
          <h1>Customers</h1>
        </div>
      </header>
      {error && <p className="err">{error}</p>}
      <section className="grid-2">
        <div className="panel">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>EXNG</th>
                <th>BVN</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {rows.map((c) => (
                <tr key={c.id}>
                  <td>
                    <strong>
                      {c.firstName} {c.lastName}
                    </strong>
                    <div className="muted">{c.qxUid}</div>
                  </td>
                  <td>{c.exngDisplay}</td>
                  <td>{c.bvnOnFile ? `Yes ···${c.bvnLast4}` : 'No'}</td>
                  <td>
                    <Link to={`/customers/${c.id}`}>Open</Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <form className="panel form" onSubmit={onCreate}>
          <h2>New customer</h2>
          <label>
            First name
            <input value={firstName} onChange={(e) => setFirstName(e.target.value)} required />
          </label>
          <label>
            Last name
            <input value={lastName} onChange={(e) => setLastName(e.target.value)} required />
          </label>
          <label>
            Phone
            <input value={phone} onChange={(e) => setPhone(e.target.value)} required />
          </label>
          <label className="check">
            <input type="checkbox" checked={bvnOnFile} onChange={(e) => setBvnOnFile(e.target.checked)} />
            BVN on file
          </label>
          <button type="submit">Create</button>
        </form>
      </section>
    </div>
  );
}

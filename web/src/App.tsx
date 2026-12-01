import { NavLink, Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { useAuth } from './auth';
import BackingPage from './pages/Backing';
import CardsPage from './pages/Cards';
import CollectPage from './pages/Collect';
import CustomerDetail from './pages/CustomerDetail';
import CustomersPage from './pages/Customers';
import Overview from './pages/Overview';
import Login from './pages/Login';
import PartnersPage from './pages/Partners';

function Shell() {
  const { staff, signOut } = useAuth();
  const location = useLocation();
  if (!staff) return null;

  const links = [
    { to: '/', label: 'Overview', end: true },
    { to: '/customers', label: 'Customers' },
    { to: '/cards', label: 'Cards' },
    { to: '/collect', label: 'Collect' },
    { to: '/backing', label: 'Backing' },
    { to: '/partners', label: 'Partners' },
  ];

  return (
    <div className="shell">
      <aside className="rail">
        <div className="brand">
          <img src="/mark.svg" alt="" />
          <div>
            <strong>EasyExchange</strong>
            <span>EXNG Middleware</span>
          </div>
        </div>
        <nav>
          {links.map((l) => (
            <NavLink key={l.to} to={l.to} end={l.end} className={({ isActive }) => (isActive ? 'on' : undefined)}>
              {l.label}
            </NavLink>
          ))}
        </nav>
        <div className="me">
          <div>
            <strong>
              {staff.firstName} {staff.lastName}
            </strong>
            <span>{staff.role}</span>
          </div>
          <button type="button" className="ghost" onClick={signOut}>
            Sign out
          </button>
        </div>
      </aside>
      <main key={location.pathname} className="stage">
        <Routes>
          <Route path="/" element={<Overview />} />
          <Route path="/customers" element={<CustomersPage />} />
          <Route path="/customers/:id" element={<CustomerDetail />} />
          <Route path="/cards" element={<CardsPage />} />
          <Route path="/collect" element={<CollectPage />} />
          <Route path="/backing" element={<BackingPage />} />
          <Route path="/partners" element={<PartnersPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  );
}

export default function App() {
  const { staff, ready } = useAuth();
  if (!ready) return <div className="boot">EasyExchange</div>;
  if (!staff) {
    return (
      <Routes>
        <Route path="*" element={<Login />} />
      </Routes>
    );
  }
  return <Shell />;
}

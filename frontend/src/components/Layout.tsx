import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuthStore } from '../store/authStore';

const links = [
  ['/', 'Панель'],
  ['/vehicles', 'Автопарк'],
  ['/drivers', 'Водители'],
  ['/users', 'Пользователи'],
  ['/telemetry', 'Телематика'],
  ['/fuel', 'Топливо'],
  ['/routes', 'Маршруты'],
  ['/maintenance', 'ТО'],
  ['/alerts', 'Тревоги'],
  ['/use-cases', 'Бизнес-сценарии']
];

export function Layout() {
  const user = useAuthStore((state) => state.user);
  const logout = useAuthStore((state) => state.logout);
  const navigate = useNavigate();

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">FC</div>
          <div>
            <b>Fleet Control</b>
            <span>Телематика и топливо</span>
          </div>
        </div>
        <nav>
          {links.map(([to, label]) => (
            <NavLink key={to} to={to} className={({ isActive }) => (isActive ? 'active' : '')}>
              {label}
            </NavLink>
          ))}
        </nav>
        <div className="user-card">
          <span>{user?.fullName}</span>
          <small>{user?.role}</small>
          <button onClick={() => { logout(); navigate('/login'); }}>Выйти</button>
        </div>
      </aside>
      <main className="main">
        <Outlet />
      </main>
    </div>
  );
}

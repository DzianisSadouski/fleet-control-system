import { useEffect } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { Layout } from './components/Layout';
import { useAuthStore } from './store/authStore';
import { LoginPage } from './pages/LoginPage';
import { DashboardPage } from './pages/DashboardPage';
import { VehiclesPage } from './pages/VehiclesPage';
import { DriversPage } from './pages/DriversPage';
import { UsersPage } from './pages/UsersPage';
import { TelemetryPage } from './pages/TelemetryPage';
import { FuelPage } from './pages/FuelPage';
import { RoutesPage } from './pages/RoutesPage';
import { MaintenancePage } from './pages/MaintenancePage';
import { AlertsPage } from './pages/AlertsPage';
import { UseCasesPage } from './pages/UseCasesPage';

function Protected() {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);
  return isAuthenticated ? <Layout /> : <Navigate to="/login" replace />;
}

export default function App() {
  const hydrate = useAuthStore((state) => state.hydrate);
  useEffect(() => hydrate(), [hydrate]);

  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<Protected />}>
        <Route path="/" element={<DashboardPage />} />
        <Route path="/vehicles" element={<VehiclesPage />} />
        <Route path="/drivers" element={<DriversPage />} />
        <Route path="/users" element={<UsersPage />} />
        <Route path="/telemetry" element={<TelemetryPage />} />
        <Route path="/fuel" element={<FuelPage />} />
        <Route path="/routes" element={<RoutesPage />} />
        <Route path="/maintenance" element={<MaintenancePage />} />
        <Route path="/alerts" element={<AlertsPage />} />
        <Route path="/use-cases" element={<UseCasesPage />} />
      </Route>
    </Routes>
  );
}

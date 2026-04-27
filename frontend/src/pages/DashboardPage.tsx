import { useQuery } from '@tanstack/react-query';
import { api } from '../api/client';
import { PageHeader } from '../components/PageHeader';
import { StatCard } from '../components/StatCard';
import type { Dashboard, FleetAnalytics } from '../types';

export function DashboardPage() {
  const { data, isLoading } = useQuery({
    queryKey: ['dashboard'],
    queryFn: async () => (await api.get<Dashboard>('/dashboard')).data
  });
  const { data: analytics } = useQuery({
    queryKey: ['dashboard-analytics'],
    queryFn: async () => (await api.get<FleetAnalytics>('/dashboard/analytics')).data
  });

  if (isLoading) return <div className="loader">Загрузка панели...</div>;

  return (
    <>
      <PageHeader title="Оперативная панель" description="Сводка по автопарку, тревогам, топливу и последним данным телематики." />
      <section className="hero-card">
        <div>
          <span>Fleet Control System</span>
          <h2>Система управления автопарком с телематикой и контролем топлива</h2>
          <p>JWT/RBAC, PostgreSQL, Redis-кэш последней телематики, внешние API маршрутов и погоды, аналитика через JPA и JdbcTemplate.</p>
        </div>
        <div className="hero-metrics">
          <b>{analytics?.telemetryRecords24h ?? 0}</b>
          <small>записей телематики за 24 часа</small>
        </div>
      </section>
      <section className="stats-grid">
        <StatCard title="ТС всего" value={data?.vehiclesTotal ?? 0} hint="в базе автопарка" />
        <StatCard title="Активные ТС" value={data?.vehiclesActive ?? 0} hint="готовы к рейсам" />
        <StatCard title="Свободные водители" value={data?.driversAvailable ?? 0} />
        <StatCard title="Открытые тревоги" value={data?.openAlerts ?? 0} />
        <StatCard title="Топливо за месяц" value={`${data?.fuelLitersMonth ?? 0} л`} hint={`${data?.fuelSpentMonth ?? 0} BYN`} />
        <StatCard title="Средняя норма" value={`${data?.averageFleetConsumption ?? 0} л/100 км`} />
      </section>
      <section className="stats-grid three">
        <StatCard title="Топливо всего" value={`${analytics?.totalFuelLiters ?? 0} л`} hint={`${analytics?.totalFuelAmount ?? 0} BYN`} />
        <StatCard title="Критические тревоги" value={analytics?.criticalOpenAlerts ?? 0} hint="открытые" />
        <StatCard title="Средний уровень топлива" value={`${analytics?.averageRecordedFuelLevel ?? 0} л`} hint="по телематике" />
      </section>
      <section className="card">
        <h2>Состояние машин</h2>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Госномер</th><th>Модель</th><th>Топливо</th><th>Пробег</th><th>Статус</th><th>Последняя связь</th></tr></thead>
            <tbody>
              {data?.vehicleHealth.map((item) => (
                <tr key={item.vehicleId}>
                  <td>{item.plateNumber}</td>
                  <td>{item.model}</td>
                  <td>{item.fuelLevelLiters} л</td>
                  <td>{item.odometerKm} км</td>
                  <td><span className="badge">{item.status}</span></td>
                  <td>{item.lastSeen}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
      <section className="card">
        <h2>Топ автомобилей по объему заправок</h2>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Госномер</th><th>Модель</th><th>Литры</th><th>Сумма</th></tr></thead>
            <tbody>{analytics?.topFuelConsumers.map((item) => <tr key={item.vehicleId}>
              <td><b>{item.plateNumber}</b></td><td>{item.model}</td><td>{item.liters} л</td><td>{item.amount} BYN</td>
            </tr>)}</tbody>
          </table>
        </div>
      </section>
    </>
  );
}

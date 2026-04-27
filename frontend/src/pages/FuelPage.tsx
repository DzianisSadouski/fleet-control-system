import { FormEvent, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../api/client';
import { PageHeader } from '../components/PageHeader';
import { StatCard } from '../components/StatCard';
import type { FuelReport, FuelTransaction, PageResponse, Vehicle } from '../types';

export function FuelPage() {
  const queryClient = useQueryClient();
  const { data: vehicles } = useQuery({ queryKey: ['vehicles-for-fuel'], queryFn: async () => (await api.get<PageResponse<Vehicle>>('/vehicles', { params: { size: 50 } })).data });
  const selectedVehicleId = vehicles?.content[0]?.id;
  const [form, setForm] = useState({ vehicleId: 1, liters: 20, amount: 80, stationName: 'АЗС демо', odometerKm: 1000 });
  const { data: transactions } = useQuery({ queryKey: ['fuel-transactions'], queryFn: async () => (await api.get<PageResponse<FuelTransaction>>('/fuel/transactions', { params: { size: 30 } })).data });
  const { data: report } = useQuery({ queryKey: ['fuel-report', selectedVehicleId], enabled: Boolean(selectedVehicleId), queryFn: async () => (await api.get<FuelReport>(`/fuel/reports/vehicles/${selectedVehicleId}`)).data });
  const create = useMutation({ mutationFn: async () => (await api.post('/fuel/transactions', form)).data, onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['fuel-transactions'] }); queryClient.invalidateQueries({ queryKey: ['fuel-report'] }); queryClient.invalidateQueries({ queryKey: ['alerts'] }); } });
  function submit(e: FormEvent) { e.preventDefault(); create.mutate(); }

  return (
    <>
      <PageHeader title="Контроль топлива" description="Регистрация заправок, отчёт по расходу и поиск отклонений от нормативов." />
      {report && <section className="stats-grid"><StatCard title="ТС" value={report.plateNumber} /><StatCard title="Литры" value={`${report.totalLiters} л`} /><StatCard title="Сумма" value={`${report.totalAmount} BYN`} /><StatCard title="Факт" value={`${report.actualConsumptionPer100km} л/100 км`} /><StatCard title="Отклонение" value={`${report.deviationPercent}%`} hint={report.anomalyDetected ? 'есть аномалия' : 'норма'} /></section>}
      <section className="two-column">
        <div className="card table-wrap"><table><thead><tr><th>ТС</th><th>Дата</th><th>Литры</th><th>Сумма</th><th>АЗС</th><th>Пробег</th></tr></thead><tbody>{transactions?.content.map((tx) => <tr key={tx.id}><td>{tx.plateNumber}</td><td>{tx.transactionTime}</td><td>{tx.liters}</td><td>{tx.amount}</td><td>{tx.stationName}</td><td>{tx.odometerKm}</td></tr>)}</tbody></table></div>
        <form className="card form-card" onSubmit={submit}>
          <h2>Новая заправка</h2>
          <label>Автомобиль<select value={form.vehicleId} onChange={(e) => setForm({ ...form, vehicleId: Number(e.target.value) })}>{vehicles?.content.map((v) => <option key={v.id} value={v.id}>{v.plateNumber}</option>)}</select></label>
          <label>Литры<input type="number" value={form.liters} onChange={(e) => setForm({ ...form, liters: Number(e.target.value) })} /></label>
          <label>Сумма<input type="number" value={form.amount} onChange={(e) => setForm({ ...form, amount: Number(e.target.value) })} /></label>
          <label>АЗС<input value={form.stationName} onChange={(e) => setForm({ ...form, stationName: e.target.value })} /></label>
          <label>Пробег<input type="number" value={form.odometerKm} onChange={(e) => setForm({ ...form, odometerKm: Number(e.target.value) })} /></label>
          <button>Сохранить</button>
        </form>
      </section>
    </>
  );
}

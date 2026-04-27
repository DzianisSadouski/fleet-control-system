import { FormEvent, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../api/client';
import { PageHeader } from '../components/PageHeader';
import type { PageResponse, RouteAssignment, Vehicle } from '../types';

export function RoutesPage() {
  const queryClient = useQueryClient();
  const { data: vehicles } = useQuery({ queryKey: ['vehicles-for-routes'], queryFn: async () => (await api.get<PageResponse<Vehicle>>('/vehicles', { params: { size: 50 } })).data });
  const { data: routes } = useQuery({ queryKey: ['routes'], queryFn: async () => (await api.get<PageResponse<RouteAssignment>>('/routes', { params: { size: 50 } })).data });
  const [form, setForm] = useState({ vehicleId: 1, originAddress: 'Минск, пр-т Независимости', destinationAddress: 'Борисов, ул. Гагарина', originLat: 53.9023, originLon: 27.5619, destinationLat: 54.2241, destinationLon: 28.5110 });
  const plan = useMutation({ mutationFn: async () => (await api.post('/routes/plan', form)).data, onSuccess: () => queryClient.invalidateQueries({ queryKey: ['routes'] }) });
  function submit(e: FormEvent) { e.preventDefault(); plan.mutate(); }
  return (
    <>
      <PageHeader title="Маршруты" description="Планирование рейсов с расчётом дистанции и погодными условиями." />
      <section className="two-column">
        <div className="card table-wrap"><table><thead><tr><th>ТС</th><th>Откуда</th><th>Куда</th><th>Км</th><th>Мин</th><th>Погода</th><th>Статус</th></tr></thead><tbody>{routes?.content.map((r) => <tr key={r.id}><td>{r.plateNumber}</td><td>{r.originAddress}</td><td>{r.destinationAddress}</td><td>{r.plannedDistanceKm}</td><td>{r.plannedDurationMinutes}</td><td>{r.weatherSummary}</td><td><span className="badge">{r.status}</span></td></tr>)}</tbody></table></div>
        <form className="card form-card" onSubmit={submit}>
          <h2>Новый маршрут</h2>
          <label>Автомобиль<select value={form.vehicleId} onChange={(e) => setForm({ ...form, vehicleId: Number(e.target.value) })}>{vehicles?.content.map((v) => <option key={v.id} value={v.id}>{v.plateNumber}</option>)}</select></label>
          <label>Откуда<input value={form.originAddress} onChange={(e) => setForm({ ...form, originAddress: e.target.value })} /></label>
          <label>Куда<input value={form.destinationAddress} onChange={(e) => setForm({ ...form, destinationAddress: e.target.value })} /></label>
          <label>Широта старта<input type="number" step="0.0001" value={form.originLat} onChange={(e) => setForm({ ...form, originLat: Number(e.target.value) })} /></label>
          <label>Долгота старта<input type="number" step="0.0001" value={form.originLon} onChange={(e) => setForm({ ...form, originLon: Number(e.target.value) })} /></label>
          <label>Широта финиша<input type="number" step="0.0001" value={form.destinationLat} onChange={(e) => setForm({ ...form, destinationLat: Number(e.target.value) })} /></label>
          <label>Долгота финиша<input type="number" step="0.0001" value={form.destinationLon} onChange={(e) => setForm({ ...form, destinationLon: Number(e.target.value) })} /></label>
          <button>Рассчитать и сохранить</button>
        </form>
      </section>
    </>
  );
}

import { FormEvent, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../api/client';
import { PageHeader } from '../components/PageHeader';
import type { MaintenanceTask, PageResponse, Vehicle } from '../types';

export function MaintenancePage() {
  const queryClient = useQueryClient();
  const { data: vehicles } = useQuery({ queryKey: ['vehicles-for-maintenance'], queryFn: async () => (await api.get<PageResponse<Vehicle>>('/vehicles', { params: { size: 50 } })).data });
  const { data } = useQuery({ queryKey: ['maintenance'], queryFn: async () => (await api.get<PageResponse<MaintenanceTask>>('/maintenance', { params: { size: 50 } })).data });
  const [form, setForm] = useState({ vehicleId: 1, title: 'Плановое ТО', odometerDue: 150000, cost: 250, description: 'Замена масла и диагностика' });
  const create = useMutation({ mutationFn: async () => (await api.post('/maintenance', form)).data, onSuccess: () => queryClient.invalidateQueries({ queryKey: ['maintenance'] }) });
  const complete = useMutation({ mutationFn: async (id: number) => (await api.patch(`/maintenance/${id}/complete`)).data, onSuccess: () => queryClient.invalidateQueries({ queryKey: ['maintenance'] }) });
  function submit(e: FormEvent) { e.preventDefault(); create.mutate(); }
  return (
    <>
      <PageHeader title="Техническое обслуживание" description="Плановые работы по дате и пробегу." />
      <section className="two-column">
        <div className="card table-wrap"><table><thead><tr><th>ТС</th><th>Задача</th><th>Пробег</th><th>Стоимость</th><th>Статус</th><th></th></tr></thead><tbody>{data?.content.map((t) => <tr key={t.id}><td>{t.plateNumber}</td><td>{t.title}</td><td>{t.odometerDue}</td><td>{t.cost}</td><td><span className="badge">{t.status}</span></td><td>{t.status !== 'DONE' && <button onClick={() => complete.mutate(t.id)}>Готово</button>}</td></tr>)}</tbody></table></div>
        <form className="card form-card" onSubmit={submit}>
          <h2>Новая задача ТО</h2>
          <label>Автомобиль<select value={form.vehicleId} onChange={(e) => setForm({ ...form, vehicleId: Number(e.target.value) })}>{vehicles?.content.map((v) => <option key={v.id} value={v.id}>{v.plateNumber}</option>)}</select></label>
          <label>Название<input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} /></label>
          <label>Пробег ТО<input type="number" value={form.odometerDue} onChange={(e) => setForm({ ...form, odometerDue: Number(e.target.value) })} /></label>
          <label>Стоимость<input type="number" value={form.cost} onChange={(e) => setForm({ ...form, cost: Number(e.target.value) })} /></label>
          <label>Описание<textarea value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} /></label>
          <button>Создать</button>
        </form>
      </section>
    </>
  );
}

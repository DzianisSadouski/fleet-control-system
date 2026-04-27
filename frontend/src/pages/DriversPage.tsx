import { FormEvent, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api, apiError } from '../api/client';
import { PageHeader } from '../components/PageHeader';
import type { Driver, PageResponse } from '../types';

type DriverForm = {
  fullName: string;
  licenseNumber: string;
  phone: string;
  status: Driver['status'];
};

const emptyDriverForm: DriverForm = { fullName: '', licenseNumber: '', phone: '', status: 'AVAILABLE' };

export function DriversPage() {
  const queryClient = useQueryClient();
  const [q, setQ] = useState('');
  const [status, setStatus] = useState('');
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState<DriverForm>(emptyDriverForm);
  const [error, setError] = useState('');
  const { data } = useQuery({
    queryKey: ['drivers', q, status],
    queryFn: async () => (await api.get<PageResponse<Driver>>('/drivers', { params: { q, status: status || undefined, size: 50 } })).data
  });
  const save = useMutation({
    mutationFn: async () => editingId ? (await api.put(`/drivers/${editingId}`, form)).data : (await api.post('/drivers', form)).data,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['drivers'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      setForm(emptyDriverForm);
      setEditingId(null);
      setError('');
    },
    onError: (err) => setError(apiError(err))
  });
  const remove = useMutation({
    mutationFn: async (id: number) => (await api.delete(`/drivers/${id}`)).data,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['drivers'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
    },
    onError: (err) => setError(apiError(err))
  });

  function submit(e: FormEvent) { e.preventDefault(); save.mutate(); }
  function edit(driver: Driver) {
    setEditingId(driver.id);
    setForm({ fullName: driver.fullName, licenseNumber: driver.licenseNumber, phone: driver.phone ?? '', status: driver.status });
    setError('');
  }
  function cancelEdit() {
    setEditingId(null);
    setForm(emptyDriverForm);
    setError('');
  }

  return (
    <>
      <PageHeader title="Водители" description="Справочник водителей, статусы доступности и мягкая блокировка без потери истории рейсов." />
      <section className="two-column wide-form">
        <div className="card">
          <div className="toolbar">
            <input placeholder="Поиск по ФИО или правам" value={q} onChange={(e) => setQ(e.target.value)} />
            <select value={status} onChange={(e) => setStatus(e.target.value)}>
              <option value="">Все статусы</option>
              <option value="AVAILABLE">AVAILABLE</option>
              <option value="ON_ROUTE">ON_ROUTE</option>
              <option value="VACATION">VACATION</option>
              <option value="BLOCKED">BLOCKED</option>
            </select>
          </div>
          <div className="table-wrap">
            <table>
              <thead><tr><th>ФИО</th><th>Права</th><th>Телефон</th><th>Статус</th><th></th></tr></thead>
              <tbody>{data?.content.map((d) => <tr key={d.id}>
                <td><b>{d.fullName}</b></td>
                <td>{d.licenseNumber}</td>
                <td>{d.phone || '—'}</td>
                <td><span className="badge">{d.status}</span></td>
                <td className="row-actions">
                  <button className="secondary" onClick={() => edit(d)}>Редактировать</button>
                  <button className="danger" onClick={() => window.confirm('Заблокировать водителя?') && remove.mutate(d.id)}>Блокировать</button>
                </td>
              </tr>)}</tbody>
            </table>
          </div>
        </div>
        <form className="card form-card" onSubmit={submit}>
          <h2>{editingId ? 'Редактирование водителя' : 'Новый водитель'}</h2>
          {error && <div className="error">{error}</div>}
          <label>ФИО<input value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required /></label>
          <label>Номер прав<input value={form.licenseNumber} onChange={(e) => setForm({ ...form, licenseNumber: e.target.value })} required /></label>
          <label>Телефон<input value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} /></label>
          <label>Статус<select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value as Driver['status'] })}>
            <option value="AVAILABLE">AVAILABLE</option><option value="ON_ROUTE">ON_ROUTE</option><option value="VACATION">VACATION</option><option value="BLOCKED">BLOCKED</option>
          </select></label>
          <div className="form-actions">
            <button disabled={save.isPending}>{editingId ? 'Сохранить' : 'Добавить'}</button>
            {editingId && <button type="button" className="secondary" onClick={cancelEdit}>Отмена</button>}
          </div>
        </form>
      </section>
    </>
  );
}

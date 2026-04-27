import { FormEvent, useMemo, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api, apiError } from '../api/client';
import { PageHeader } from '../components/PageHeader';
import type { Driver, PageResponse, Vehicle } from '../types';

type VehicleForm = {
  plateNumber: string;
  vin: string;
  model: string;
  manufactureYear: number;
  fuelType: Vehicle['fuelType'];
  tankCapacityLiters: number;
  averageConsumptionPer100km: number;
  odometerKm: number;
  status: Vehicle['status'];
  assignedDriverId: string;
};

const emptyVehicleForm: VehicleForm = {
  plateNumber: '',
  vin: '',
  model: '',
  manufactureYear: 2022,
  fuelType: 'DIESEL',
  tankCapacityLiters: 70,
  averageConsumptionPer100km: 10,
  odometerKm: 0,
  status: 'ACTIVE',
  assignedDriverId: ''
};

export function VehiclesPage() {
  const queryClient = useQueryClient();
  const [q, setQ] = useState('');
  const [status, setStatus] = useState('');
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState<VehicleForm>(emptyVehicleForm);
  const [error, setError] = useState('');

  const { data } = useQuery({
    queryKey: ['vehicles', q, status],
    queryFn: async () => (await api.get<PageResponse<Vehicle>>('/vehicles', { params: { q, status: status || undefined, size: 50 } })).data
  });
  const { data: drivers } = useQuery({
    queryKey: ['drivers', 'vehicle-form'],
    queryFn: async () => (await api.get<PageResponse<Driver>>('/drivers', { params: { size: 100 } })).data
  });

  const payload = useMemo(() => ({
    ...form,
    assignedDriverId: form.assignedDriverId ? Number(form.assignedDriverId) : null
  }), [form]);

  const save = useMutation({
    mutationFn: async () => editingId
      ? (await api.put(`/vehicles/${editingId}`, payload)).data
      : (await api.post('/vehicles', payload)).data,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['vehicles'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
      setForm(emptyVehicleForm);
      setEditingId(null);
      setError('');
    },
    onError: (err) => setError(apiError(err))
  });

  const remove = useMutation({
    mutationFn: async (id: number) => (await api.delete(`/vehicles/${id}`)).data,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['vehicles'] });
      queryClient.invalidateQueries({ queryKey: ['dashboard'] });
    },
    onError: (err) => setError(apiError(err))
  });

  function submit(event: FormEvent) {
    event.preventDefault();
    save.mutate();
  }

  function edit(vehicle: Vehicle) {
    setEditingId(vehicle.id);
    setForm({
      plateNumber: vehicle.plateNumber,
      vin: vehicle.vin,
      model: vehicle.model,
      manufactureYear: vehicle.manufactureYear,
      fuelType: vehicle.fuelType,
      tankCapacityLiters: vehicle.tankCapacityLiters,
      averageConsumptionPer100km: vehicle.averageConsumptionPer100km,
      odometerKm: vehicle.odometerKm,
      status: vehicle.status,
      assignedDriverId: vehicle.assignedDriverId ? String(vehicle.assignedDriverId) : ''
    });
    setError('');
  }

  function cancelEdit() {
    setEditingId(null);
    setForm(emptyVehicleForm);
    setError('');
  }

  return (
    <>
      <PageHeader title="Автопарк" description="Управление автомобилями, нормами расхода, пробегом и назначенными водителями." />
      <section className="two-column wide-form">
        <div className="card">
          <div className="toolbar">
            <input placeholder="Поиск по номеру, VIN, модели" value={q} onChange={(e) => setQ(e.target.value)} />
            <select value={status} onChange={(e) => setStatus(e.target.value)}>
              <option value="">Все статусы</option>
              <option value="ACTIVE">ACTIVE</option>
              <option value="IN_SERVICE">IN_SERVICE</option>
              <option value="MAINTENANCE">MAINTENANCE</option>
              <option value="DECOMMISSIONED">DECOMMISSIONED</option>
            </select>
          </div>
          <div className="table-wrap">
            <table>
              <thead><tr><th>Номер</th><th>Модель</th><th>Топливо</th><th>Норма</th><th>Пробег</th><th>Водитель</th><th>Статус</th><th></th></tr></thead>
              <tbody>{data?.content.map((v) => <tr key={v.id}>
                <td><b>{v.plateNumber}</b><br /><small className="muted">{v.vin}</small></td>
                <td>{v.model}<br /><small className="muted">{v.manufactureYear}</small></td>
                <td>{v.fuelType}</td>
                <td>{v.averageConsumptionPer100km} л/100 км</td>
                <td>{v.odometerKm} км</td>
                <td>{v.assignedDriverName ?? '—'}</td>
                <td><span className="badge">{v.status}</span></td>
                <td className="row-actions">
                  <button className="secondary" onClick={() => edit(v)}>Редактировать</button>
                  <button className="danger" onClick={() => window.confirm('Списать автомобиль?') && remove.mutate(v.id)}>Списать</button>
                </td>
              </tr>)}</tbody>
            </table>
          </div>
        </div>
        <form className="card form-card" onSubmit={submit}>
          <h2>{editingId ? 'Редактирование автомобиля' : 'Новый автомобиль'}</h2>
          {error && <div className="error">{error}</div>}
          <label>Госномер<input value={form.plateNumber} onChange={(e) => setForm({ ...form, plateNumber: e.target.value })} required /></label>
          <label>VIN<input value={form.vin} onChange={(e) => setForm({ ...form, vin: e.target.value })} required /></label>
          <label>Модель<input value={form.model} onChange={(e) => setForm({ ...form, model: e.target.value })} required /></label>
          <label>Год<input type="number" value={form.manufactureYear} onChange={(e) => setForm({ ...form, manufactureYear: Number(e.target.value) })} /></label>
          <label>Тип топлива<select value={form.fuelType} onChange={(e) => setForm({ ...form, fuelType: e.target.value as Vehicle['fuelType'] })}>
            <option value="DIESEL">DIESEL</option><option value="GASOLINE">GASOLINE</option><option value="LPG">LPG</option><option value="ELECTRIC">ELECTRIC</option><option value="HYBRID">HYBRID</option>
          </select></label>
          <label>Бак, л<input type="number" value={form.tankCapacityLiters} onChange={(e) => setForm({ ...form, tankCapacityLiters: Number(e.target.value) })} /></label>
          <label>Норма, л/100 км<input type="number" value={form.averageConsumptionPer100km} onChange={(e) => setForm({ ...form, averageConsumptionPer100km: Number(e.target.value) })} /></label>
          <label>Пробег, км<input type="number" value={form.odometerKm} onChange={(e) => setForm({ ...form, odometerKm: Number(e.target.value) })} /></label>
          <label>Водитель<select value={form.assignedDriverId} onChange={(e) => setForm({ ...form, assignedDriverId: e.target.value })}>
            <option value="">Не назначен</option>
            {drivers?.content.map((driver) => <option key={driver.id} value={driver.id}>{driver.fullName}</option>)}
          </select></label>
          <label>Статус<select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value as Vehicle['status'] })}>
            <option value="ACTIVE">ACTIVE</option><option value="IN_SERVICE">IN_SERVICE</option><option value="MAINTENANCE">MAINTENANCE</option><option value="DECOMMISSIONED">DECOMMISSIONED</option>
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

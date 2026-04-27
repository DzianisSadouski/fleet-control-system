import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../api/client';
import { PageHeader } from '../components/PageHeader';
import type { PageResponse, Telemetry, Vehicle } from '../types';

export function TelemetryPage() {
  const queryClient = useQueryClient();
  const { data: vehicles } = useQuery({ queryKey: ['vehicles-short'], queryFn: async () => (await api.get<PageResponse<Vehicle>>('/vehicles', { params: { size: 50 } })).data });
  const [vehicleId, setVehicleId] = useState<number | undefined>(undefined);
  const selectedId = vehicleId ?? vehicles?.content[0]?.id;
  const { data: latest } = useQuery({ queryKey: ['latest', selectedId], enabled: Boolean(selectedId), queryFn: async () => (await api.get<Telemetry>(`/telematics/vehicles/${selectedId}/latest`)).data });
  const { data: track } = useQuery({ queryKey: ['track', selectedId], enabled: Boolean(selectedId), queryFn: async () => (await api.get<Telemetry[]>(`/telematics/vehicles/${selectedId}/track`)).data });
  const simulate = useMutation({ mutationFn: async () => (await api.post<Telemetry>(`/telematics/simulate/${selectedId}`)).data, onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['latest'] }); queryClient.invalidateQueries({ queryKey: ['track'] }); queryClient.invalidateQueries({ queryKey: ['dashboard'] }); } });

  return (
    <>
      <PageHeader title="Телематика" description="Последние координаты, скорость, пробег и уровень топлива по данным GPS-устройства." />
      <section className="card">
        <div className="toolbar">
          <select value={selectedId} onChange={(e) => setVehicleId(Number(e.target.value))}>{vehicles?.content.map((v) => <option key={v.id} value={v.id}>{v.plateNumber} — {v.model}</option>)}</select>
          <button onClick={() => simulate.mutate()}>Сымитировать пакет телематики</button>
        </div>
        {latest && <div className="telemetry-grid"><div><b>{latest.plateNumber}</b><span>{latest.recordedAt}</span></div><div>Скорость<br/><b>{latest.speedKmh} км/ч</b></div><div>Топливо<br/><b>{latest.fuelLevelLiters} л</b></div><div>Пробег<br/><b>{latest.odometerKm} км</b></div><div>Координаты<br/><b>{latest.latitude}, {latest.longitude}</b></div></div>}
      </section>
      <section className="card table-wrap">
        <h2>Трек за 24 часа</h2>
        <table><thead><tr><th>Время</th><th>Скорость</th><th>Пробег</th><th>Топливо</th><th>GPS</th></tr></thead><tbody>{track?.map((t) => <tr key={t.id}><td>{t.recordedAt}</td><td>{t.speedKmh}</td><td>{t.odometerKm}</td><td>{t.fuelLevelLiters}</td><td>{t.latitude}, {t.longitude}</td></tr>)}</tbody></table>
      </section>
    </>
  );
}

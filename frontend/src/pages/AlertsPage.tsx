import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '../api/client';
import { PageHeader } from '../components/PageHeader';
import type { Alert, PageResponse } from '../types';

export function AlertsPage() {
  const queryClient = useQueryClient();
  const { data } = useQuery({ queryKey: ['alerts'], queryFn: async () => (await api.get<PageResponse<Alert>>('/alerts', { params: { size: 50, onlyOpen: true } })).data });
  const resolve = useMutation({ mutationFn: async (id: number) => (await api.patch(`/alerts/${id}/resolve`)).data, onSuccess: () => queryClient.invalidateQueries({ queryKey: ['alerts'] }) });
  return (
    <>
      <PageHeader title="Тревоги" description="События, сформированные модулем телематики, топлива и ТО." />
      <section className="card table-wrap"><table><thead><tr><th>ТС</th><th>Тип</th><th>Важность</th><th>Сообщение</th><th>Создано</th><th></th></tr></thead><tbody>{data?.content.map((a) => <tr key={a.id}><td>{a.plateNumber}</td><td>{a.type}</td><td><span className={`badge severity-${a.severity.toLowerCase()}`}>{a.severity}</span></td><td>{a.message}</td><td>{a.createdAt}</td><td><button onClick={() => resolve.mutate(a.id)}>Закрыть</button></td></tr>)}</tbody></table></section>
    </>
  );
}

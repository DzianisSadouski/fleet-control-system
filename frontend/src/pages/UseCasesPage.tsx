import { useQuery } from '@tanstack/react-query';
import { api } from '../api/client';
import { PageHeader } from '../components/PageHeader';
import type { UseCaseInfo } from '../types';

export function UseCasesPage() {
  const { data } = useQuery({ queryKey: ['use-cases'], queryFn: async () => (await api.get<UseCaseInfo[]>('/use-cases')).data });
  return (
    <>
      <PageHeader title="Бизнес-сценарии" description="Каталог use cases: часть найдена через кастомную аннотацию и Reflection API, часть зафиксирована как функциональные требования." />
      <section className="card">
        <div className="section-title">
          <h2>Варианты использования</h2>
          <span className="badge">{data?.length ?? 0} сценариев</span>
        </div>
        <div className="use-case-list">
          {data?.map((item) => <article key={item.beanName}><small>{item.beanName}</small><h3>{item.name}</h3><p>{item.description}</p><small>{item.className}</small></article>)}
        </div>
      </section>
    </>
  );
}

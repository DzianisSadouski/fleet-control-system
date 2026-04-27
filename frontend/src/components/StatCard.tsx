type Props = {
  title: string;
  value: string | number;
  hint?: string;
};

export function StatCard({ title, value, hint }: Props) {
  return (
    <div className="stat-card">
      <span>{title}</span>
      <b>{value}</b>
      {hint && <small>{hint}</small>}
    </div>
  );
}

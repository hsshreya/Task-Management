import React from 'react';
import { Task } from '../types';

interface Props { tasks: Task[]; }

const StatsBar: React.FC<Props> = ({ tasks }) => {
  const count = (status: string) => tasks.filter(t => t.status === status).length;
  const overdue = tasks.filter(t => {
    if (!t.dueDate || t.status === 'DONE' || t.status === 'CANCELLED') return false;
    return new Date(t.dueDate) < new Date();
  }).length;

  const stats = [
    { label: 'Total',       value: tasks.length,        color: '#94a3b8' },
    { label: 'To Do',       value: count('TODO'),        color: '#94a3b8' },
    { label: 'In Progress', value: count('IN_PROGRESS'), color: '#38bdf8' },
    { label: 'In Review',   value: count('IN_REVIEW'),   color: '#a78bfa' },
    { label: 'Done',        value: count('DONE'),        color: '#4ade80' },
    { label: 'Overdue',     value: overdue,              color: '#f87171' },
  ];

  return (
    <div style={{
      display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(100px, 1fr))',
      gap: 12, marginBottom: 24,
    }}>
      {stats.map(s => (
        <div key={s.label} style={card}>
          <div style={{ fontSize: '0.68rem', color: '#64748b', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
            {s.label}
          </div>
          <div style={{ fontSize: '1.6rem', fontWeight: 700, color: s.color, marginTop: 4 }}>
            {s.value}
          </div>
        </div>
      ))}
    </div>
  );
};

const card: React.CSSProperties = {
  background: '#1a1f2e', border: '1px solid #1e2533', borderRadius: 10, padding: '14px 16px',
};

export default StatsBar;

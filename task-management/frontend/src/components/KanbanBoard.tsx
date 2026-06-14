import React from 'react';
import { Task, TaskStatus } from '../types';
import TaskCard from './TaskCard';

interface Props { tasks: Task[]; }

const COLUMNS: { status: TaskStatus; label: string; color: string }[] = [
  { status: 'TODO',        label: 'To Do',       color: '#94a3b8' },
  { status: 'IN_PROGRESS', label: 'In Progress',  color: '#38bdf8' },
  { status: 'IN_REVIEW',   label: 'In Review',    color: '#a78bfa' },
  { status: 'DONE',        label: 'Done',         color: '#4ade80' },
];

const KanbanBoard: React.FC<Props> = ({ tasks }) => {
  return (
    <div style={{
      display: 'grid',
      gridTemplateColumns: 'repeat(auto-fill, minmax(260px, 1fr))',
      gap: 16,
      alignItems: 'start',
    }}>
      {COLUMNS.map(col => {
        const colTasks = tasks.filter(t => t.status === col.status);
        return (
          <div key={col.status} style={column}>
            {/* Column header */}
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
              <span style={{ fontSize: '0.78rem', fontWeight: 600, color: col.color, textTransform: 'uppercase', letterSpacing: '0.05em' }}>
                {col.label}
              </span>
              <span style={{ fontSize: '0.72rem', background: '#0f1117', color: '#64748b', padding: '1px 8px', borderRadius: 10 }}>
                {colTasks.length}
              </span>
            </div>

            {/* Cards */}
            <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              {colTasks.map(task => (
                <TaskCard key={task.id} task={task} />
              ))}
              {colTasks.length === 0 && (
                <div style={{ color: '#334155', fontSize: '0.8rem', textAlign: 'center', padding: '24px 0', border: '1px dashed #1e2533', borderRadius: 8 }}>
                  No tasks
                </div>
              )}
            </div>
          </div>
        );
      })}
    </div>
  );
};

const column: React.CSSProperties = {
  background: '#12161f', border: '1px solid #1e2533',
  borderRadius: 12, padding: 14,
};

export default KanbanBoard;

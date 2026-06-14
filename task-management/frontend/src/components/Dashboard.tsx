import React, { useEffect, useMemo, useState } from 'react';
import { useAppDispatch, useAppSelector } from '../hooks/useTypedRedux';
import { fetchTasks, setFilter } from '../store/tasksSlice';
import { logout } from '../store/authSlice';
import StatsBar from './StatsBar';
import KanbanBoard from './KanbanBoard';
import CreateTaskModal from './CreateTaskModal';

const Dashboard: React.FC = () => {
  const dispatch  = useAppDispatch();
  const { user }  = useAppSelector(s => s.auth);
  const { items: tasks, loading, filter } = useAppSelector(s => s.tasks);
  const [showCreate, setShowCreate] = useState(false);
  const [view, setView] = useState<'kanban' | 'list'>('kanban');

  useEffect(() => { dispatch(fetchTasks()); }, [dispatch]);

  const filtered = useMemo(() => {
    return tasks.filter(t => {
      if (filter.status && t.status !== filter.status) return false;
      if (filter.search) {
        const q = filter.search.toLowerCase();
        return t.title.toLowerCase().includes(q) ||
          (t.assigneeName?.toLowerCase().includes(q) ?? false) ||
          (t.description?.toLowerCase().includes(q) ?? false);
      }
      return true;
    });
  }, [tasks, filter]);

  return (
    <div style={{ minHeight: '100vh', background: '#0f1117', color: '#e2e8f0' }}>
      {/* Header */}
      <header style={header}>
        <div>
          <h1 style={{ fontSize: '1.25rem', fontWeight: 700 }}>✅ Task Management</h1>
          <span style={{ fontSize: '0.72rem', color: '#64748b' }}>
            {user?.role} · {user?.email}
          </span>
        </div>
        <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
          <button onClick={() => dispatch(fetchTasks())} style={ghostBtn} title="Refresh">↺</button>
          <button onClick={() => setView(v => v === 'kanban' ? 'list' : 'kanban')} style={ghostBtn}>
            {view === 'kanban' ? '☰ List' : '▦ Kanban'}
          </button>
          <button onClick={() => setShowCreate(true)} style={primaryBtn}>+ New Task</button>
          <button onClick={() => dispatch(logout())} style={ghostBtn}>Sign out</button>
        </div>
      </header>

      <main style={{ maxWidth: 1400, margin: '0 auto', padding: '28px 24px' }}>
        {/* Stats */}
        <StatsBar tasks={tasks} />

        {/* Filter bar */}
        <div style={{ display: 'flex', gap: 10, marginBottom: 20, flexWrap: 'wrap', alignItems: 'center' }}>
          <input
            placeholder="Search tasks…"
            value={filter.search}
            onChange={e => dispatch(setFilter({ search: e.target.value }))}
            style={searchInput}
          />
          <select
            value={filter.status}
            onChange={e => dispatch(setFilter({ status: e.target.value }))}
            style={select}
          >
            <option value="">All statuses</option>
            <option value="TODO">To Do</option>
            <option value="IN_PROGRESS">In Progress</option>
            <option value="IN_REVIEW">In Review</option>
            <option value="DONE">Done</option>
            <option value="CANCELLED">Cancelled</option>
          </select>
          {(filter.search || filter.status) && (
            <button
              onClick={() => dispatch(setFilter({ search: '', status: '' }))}
              style={ghostBtn}
            >Clear</button>
          )}
          <span style={{ color: '#64748b', fontSize: '0.82rem', marginLeft: 'auto' }}>
            {filtered.length} / {tasks.length} tasks
          </span>
        </div>

        {/* Content */}
        {loading ? (
          <div style={{ textAlign: 'center', color: '#64748b', padding: 60 }}>Loading tasks…</div>
        ) : view === 'kanban' ? (
          <KanbanBoard tasks={filtered} />
        ) : (
          <ListView tasks={filtered} />
        )}
      </main>

      {showCreate && <CreateTaskModal onClose={() => { setShowCreate(false); dispatch(fetchTasks()); }} />}
    </div>
  );
};

// Simple list view alternative to Kanban
const ListView: React.FC<{ tasks: import('../types').Task[] }> = ({ tasks }) => {
  const dispatch = useAppDispatch();

  if (tasks.length === 0) {
    return (
      <div style={{ textAlign: 'center', color: '#64748b', padding: 60 }}>
        No tasks found. Create one with "+ New Task".
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
      {tasks.map(task => (
        <div key={task.id} style={listRow}>
          <div style={{ flex: 1, minWidth: 0 }}>
            <span style={{ fontWeight: 500, fontSize: '0.9rem' }}>{task.title}</span>
            {task.assigneeName && (
              <span style={{ color: '#64748b', fontSize: '0.78rem', marginLeft: 12 }}>
                → {task.assigneeName}
              </span>
            )}
          </div>
          <div style={{ display: 'flex', gap: 12, alignItems: 'center', flexShrink: 0 }}>
            <span style={{ fontSize: '0.72rem', color: '#64748b' }}>{task.priority}</span>
            <span style={{ fontSize: '0.75rem', background: '#1e2533', color: '#94a3b8', padding: '2px 8px', borderRadius: 4 }}>
              {task.status.replace('_', ' ')}
            </span>
            <button
              onClick={() => dispatch(import('../store/tasksSlice').then(m => m.deleteTask(task.id)))}
              style={{ background: 'none', border: 'none', color: '#64748b', cursor: 'pointer' }}
            >✕</button>
          </div>
        </div>
      ))}
    </div>
  );
};

const header: React.CSSProperties = {
  borderBottom: '1px solid #1e2533', padding: '14px 24px',
  display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10,
};
const primaryBtn: React.CSSProperties = {
  background: '#3b82f6', color: '#fff', border: 'none', borderRadius: 8,
  padding: '7px 16px', fontWeight: 600, fontSize: '0.875rem', cursor: 'pointer',
};
const ghostBtn: React.CSSProperties = {
  background: 'none', border: '1px solid #1e2533', color: '#94a3b8',
  borderRadius: 8, padding: '6px 12px', cursor: 'pointer', fontSize: '0.82rem',
};
const searchInput: React.CSSProperties = {
  background: '#1a1f2e', border: '1px solid #1e2533', color: '#e2e8f0',
  padding: '8px 14px', borderRadius: 8, fontSize: '0.875rem', outline: 'none', minWidth: 220,
};
const select: React.CSSProperties = {
  ...searchInput, cursor: 'pointer',
};
const listRow: React.CSSProperties = {
  display: 'flex', justifyContent: 'space-between', alignItems: 'center',
  background: '#1a1f2e', border: '1px solid #1e2533', borderRadius: 8, padding: '12px 16px',
};

export default Dashboard;

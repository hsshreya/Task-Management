import React, { useState } from 'react';
import { Task, TaskStatus } from '../types';
import { useAppDispatch } from '../hooks/useTypedRedux';
import { updateTask, deleteTask } from '../store/tasksSlice';

const STATUS_COLORS: Record<TaskStatus, { bg: string; text: string }> = {
  TODO:        { bg: '#1e2533', text: '#94a3b8' },
  IN_PROGRESS: { bg: '#1e3a5f', text: '#38bdf8' },
  IN_REVIEW:   { bg: '#1e1b4b', text: '#a78bfa' },
  DONE:        { bg: '#052e16', text: '#4ade80' },
  CANCELLED:   { bg: '#1c1917', text: '#78716c' },
};

const PRIORITY_COLORS: Record<string, string> = {
  LOW: '#64748b', MEDIUM: '#fb923c', HIGH: '#f87171', URGENT: '#e11d48',
};

const STATUSES: TaskStatus[] = ['TODO','IN_PROGRESS','IN_REVIEW','DONE','CANCELLED'];

interface Props {
  task: Task;
}

const TaskCard: React.FC<Props> = ({ task }) => {
  const dispatch = useAppDispatch();
  const [expanded, setExpanded] = useState(false);
  const [confirmDelete, setConfirmDelete] = useState(false);

  const handleStatusChange = (status: TaskStatus) => {
    dispatch(updateTask({ id: task.id, data: { status } }));
  };

  const handleDelete = () => {
    if (confirmDelete) {
      dispatch(deleteTask(task.id));
    } else {
      setConfirmDelete(true);
      setTimeout(() => setConfirmDelete(false), 3000);
    }
  };

  const sc = STATUS_COLORS[task.status] ?? STATUS_COLORS.TODO;
  const dueDate = task.dueDate ? new Date(task.dueDate) : null;
  const isOverdue = dueDate && dueDate < new Date() && task.status !== 'DONE';

  return (
    <div style={cardStyle}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 8 }}>
        {/* Left: title + badges */}
        <div style={{ flex: 1, minWidth: 0 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
            <span style={{ ...statusBadge, background: sc.bg, color: sc.text }}>
              {task.status.replace('_', ' ')}
            </span>
            <span style={{ fontSize: '0.7rem', color: PRIORITY_COLORS[task.priority], fontWeight: 600 }}>
              {task.priority}
            </span>
          </div>
          <h3 style={{ fontSize: '0.95rem', fontWeight: 600, color: '#f1f5f9', marginTop: 8, lineHeight: 1.3 }}>
            {task.title}
          </h3>
          {task.description && expanded && (
            <p style={{ fontSize: '0.82rem', color: '#94a3b8', marginTop: 6, lineHeight: 1.5 }}>
              {task.description}
            </p>
          )}
        </div>

        {/* Right: actions */}
        <div style={{ display: 'flex', gap: 6, flexShrink: 0 }}>
          <button onClick={() => setExpanded(e => !e)} style={iconBtn} title="Details">
            {expanded ? '▲' : '▼'}
          </button>
          <button
            onClick={handleDelete}
            style={{ ...iconBtn, color: confirmDelete ? '#f87171' : '#64748b' }}
            title={confirmDelete ? 'Click again to confirm' : 'Delete'}
          >✕</button>
        </div>
      </div>

      {/* Meta row */}
      <div style={{ display: 'flex', gap: 16, marginTop: 10, flexWrap: 'wrap' }}>
        {task.assigneeName && (
          <span style={meta}>👤 {task.assigneeName}</span>
        )}
        {dueDate && (
          <span style={{ ...meta, color: isOverdue ? '#f87171' : '#64748b' }}>
            📅 {dueDate.toLocaleDateString()}
            {isOverdue && ' (overdue)'}
          </span>
        )}
        <span style={meta}>✍️ {task.creatorName}</span>
      </div>

      {/* Status changer */}
      {expanded && (
        <div style={{ marginTop: 12, display: 'flex', gap: 6, flexWrap: 'wrap' }}>
          {STATUSES.map(s => (
            <button
              key={s}
              onClick={() => handleStatusChange(s)}
              style={{
                ...statusBtn,
                background: task.status === s ? STATUS_COLORS[s].bg : 'transparent',
                color:      task.status === s ? STATUS_COLORS[s].text : '#64748b',
                border:     `1px solid ${task.status === s ? STATUS_COLORS[s].text + '40' : '#1e2533'}`,
              }}
            >
              {s.replace('_', ' ')}
            </button>
          ))}
        </div>
      )}
    </div>
  );
};

const cardStyle: React.CSSProperties = {
  background: '#1a1f2e', border: '1px solid #1e2533', borderRadius: 10,
  padding: 16, transition: 'border-color 0.15s',
};
const statusBadge: React.CSSProperties = {
  padding: '2px 8px', borderRadius: 4, fontSize: '0.7rem', fontWeight: 600,
};
const meta: React.CSSProperties = {
  fontSize: '0.75rem', color: '#64748b',
};
const iconBtn: React.CSSProperties = {
  background: 'none', border: 'none', color: '#64748b',
  cursor: 'pointer', padding: '2px 6px', fontSize: '0.8rem',
};
const statusBtn: React.CSSProperties = {
  padding: '3px 10px', borderRadius: 4, fontSize: '0.72rem',
  fontWeight: 600, cursor: 'pointer',
};

export default TaskCard;

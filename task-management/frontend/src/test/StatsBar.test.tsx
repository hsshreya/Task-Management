import { describe, it, expect } from 'vitest';
import { render, screen } from '@testing-library/react';
import StatsBar from '../components/StatsBar';
import { Task } from '../types';

const makeTasks = (): Task[] => [
  {
    id: '1', title: 'Task A', status: 'TODO', priority: 'HIGH',
    creatorId: 'u1', creatorName: 'Alice',
    createdAt: new Date().toISOString(), updatedAt: new Date().toISOString(),
  },
  {
    id: '2', title: 'Task B', status: 'IN_PROGRESS', priority: 'MEDIUM',
    creatorId: 'u1', creatorName: 'Alice',
    createdAt: new Date().toISOString(), updatedAt: new Date().toISOString(),
  },
  {
    id: '3', title: 'Task C', status: 'DONE', priority: 'LOW',
    creatorId: 'u2', creatorName: 'Bob',
    createdAt: new Date().toISOString(), updatedAt: new Date().toISOString(),
  },
  {
    id: '4', title: 'Overdue', status: 'IN_PROGRESS', priority: 'URGENT',
    creatorId: 'u2', creatorName: 'Bob',
    dueDate: '2020-01-01',   // past date
    createdAt: new Date().toISOString(), updatedAt: new Date().toISOString(),
  },
];

describe('StatsBar', () => {
  it('renders all stat labels', () => {
    render(<StatsBar tasks={makeTasks()} />);
    expect(screen.getByText('Total')).toBeInTheDocument();
    expect(screen.getByText('To Do')).toBeInTheDocument();
    expect(screen.getByText('In Progress')).toBeInTheDocument();
    expect(screen.getByText('Done')).toBeInTheDocument();
    expect(screen.getByText('Overdue')).toBeInTheDocument();
  });

  it('counts tasks correctly', () => {
    render(<StatsBar tasks={makeTasks()} />);
    const values = screen.getAllByText('1');
    // TODO=1, DONE=1, In Review=0... at least 2 "1"s expected
    expect(values.length).toBeGreaterThanOrEqual(2);
  });

  it('shows total count', () => {
    render(<StatsBar tasks={makeTasks()} />);
    expect(screen.getByText('4')).toBeInTheDocument();
  });

  it('renders with empty tasks', () => {
    render(<StatsBar tasks={[]} />);
    const zeros = screen.getAllByText('0');
    expect(zeros.length).toBeGreaterThan(0);
  });
});

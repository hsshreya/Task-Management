CREATE TABLE IF NOT EXISTS tasks (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title         VARCHAR(255) NOT NULL,
    description   TEXT,
    status        VARCHAR(20) NOT NULL DEFAULT 'TODO',
    priority      VARCHAR(10) NOT NULL DEFAULT 'MEDIUM',
    assignee_id   UUID,
    assignee_name VARCHAR(100),
    creator_id    UUID NOT NULL,
    creator_name  VARCHAR(100),
    due_date      DATE,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_tasks_assignee ON tasks(assignee_id);
CREATE INDEX IF NOT EXISTS idx_tasks_status   ON tasks(status);
CREATE INDEX IF NOT EXISTS idx_tasks_due_date ON tasks(due_date);

INSERT INTO tasks (title, description, status, priority, creator_id, creator_name) VALUES
  ('Set up CI/CD pipeline',   'Configure GitHub Actions for all services', 'IN_PROGRESS','HIGH',  gen_random_uuid(),'Alice Johnson'),
  ('Write API documentation', 'Document all REST endpoints with OpenAPI',  'TODO',       'MEDIUM',gen_random_uuid(),'Bob Smith'),
  ('Add integration tests',   'Cover auth and task endpoints',             'TODO',       'HIGH',  gen_random_uuid(),'Alice Johnson'),
  ('Deploy to staging',       'Deploy all services to AWS ECS staging',   'TODO',       'MEDIUM',gen_random_uuid(),'Carol White'),
  ('Performance testing',     'Run k6 load tests on task endpoints',      'DONE',       'LOW',   gen_random_uuid(),'Bob Smith');

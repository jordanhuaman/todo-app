-- Create dedicated schema for todo application
CREATE SCHEMA IF NOT EXISTS todo_app;

-- Create enum type for todo state
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'todo_state') THEN
        CREATE TYPE todo_state AS ENUM ('BACKLOG', 'IN_PROGRESS', 'DONE', 'CANCELLED');
    END IF;
END $$;

-- Create user table
CREATE TABLE todo_app.users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) DEFAULT 'USER',
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Create todo table
CREATE TABLE todo_app.todo (
    id BIGSERIAL PRIMARY KEY,
    owner_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    completed BOOLEAN DEFAULT FALSE,
    state todo_state NOT NULL DEFAULT 'BACKLOG',
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Create todo_assignments table
CREATE TABLE todo_app.todo_assignments (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    todo_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_todo_assignments_todo FOREIGN KEY (todo_id) REFERENCES todo_app.todo(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_todo_owner_id ON todo_app.todo(owner_id);
CREATE INDEX idx_todo_state ON todo_app.todo(state);
CREATE INDEX idx_todo_assignments_user_id ON todo_app.todo_assignments(user_id);
CREATE INDEX idx_todo_assignments_todo_id ON todo_app.todo_assignments(todo_id);

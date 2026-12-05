ALTER TABLE tasks
    ADD COLUMN recurrence_group_id UUID;

CREATE INDEX idx_tasks_recurrence_group
    ON tasks(user_id, recurrence_group_id);
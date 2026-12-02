
-- ==========================================
-- 1. USERS
-- Пользователи приложения
-- ==========================================

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(100) NOT NULL,

    timezone VARCHAR(60) NOT NULL DEFAULT 'UTC',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- ==========================================
-- 2. REFRESH_TOKENS
-- Токены обновления авторизации
-- ==========================================

CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL REFERENCES users(id)
        ON DELETE CASCADE,

    token_hash VARCHAR(255) NOT NULL UNIQUE,

    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_refresh_tokens_user_id
    ON refresh_tokens(user_id);


-- ==========================================
-- 3. TASKS
-- Задачи и подзадачи
-- ==========================================

CREATE TABLE tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL REFERENCES users(id)
        ON DELETE CASCADE,

    parent_task_id UUID,

    title VARCHAR(255) NOT NULL,
    description TEXT,

    status VARCHAR(30) NOT NULL DEFAULT 'NEW'
        CHECK (status IN (
            'NEW',
            'IN_PROGRESS',
            'COMPLETED',
            'CANCELLED'
        )),

    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM'
        CHECK (priority IN (
            'LOW',
            'MEDIUM',
            'HIGH'
        )),

    is_important BOOLEAN NOT NULL DEFAULT FALSE,
    is_urgent BOOLEAN NOT NULL DEFAULT FALSE,

    due_at TIMESTAMPTZ,

    estimated_duration_minutes INTEGER
        CHECK (estimated_duration_minutes >= 0),

    recurrence_rule TEXT,

    completed_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_task_parent
        FOREIGN KEY (parent_task_id, user_id)
        REFERENCES tasks(id, user_id)
        ON DELETE CASCADE,

    CONSTRAINT uq_task_id_user
        UNIQUE (id, user_id),

    CONSTRAINT chk_task_not_own_parent
        CHECK (parent_task_id IS NULL OR parent_task_id <> id)
);

CREATE INDEX idx_tasks_user_id ON tasks(user_id);
CREATE INDEX idx_tasks_due_at ON tasks(user_id, due_at);
CREATE INDEX idx_tasks_status ON tasks(user_id, status);
CREATE INDEX idx_tasks_parent_id ON tasks(parent_task_id);


-- ==========================================
-- 4. TAGS
-- Теги
-- ==========================================

CREATE TABLE tags (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL REFERENCES users(id)
        ON DELETE CASCADE,

    name VARCHAR(50) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_tag_user_name UNIQUE (user_id, name),
    CONSTRAINT uq_tag_id_user UNIQUE (id, user_id)
);


-- ==========================================
-- 5. TASK_TAGS
-- Связь задач с тегами
-- ==========================================

CREATE TABLE task_tags (
    user_id UUID NOT NULL,

    task_id UUID NOT NULL,
    tag_id UUID NOT NULL,

    PRIMARY KEY (task_id, tag_id),

    FOREIGN KEY (task_id, user_id)
        REFERENCES tasks(id, user_id)
        ON DELETE CASCADE,

    FOREIGN KEY (tag_id, user_id)
        REFERENCES tags(id, user_id)
        ON DELETE CASCADE
);

CREATE INDEX idx_task_tags_tag_id
    ON task_tags(tag_id);


-- ==========================================
-- 6. CHECKLISTS
-- Чек-листы задач
-- ==========================================

CREATE TABLE checklists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,
    task_id UUID NOT NULL,

    title VARCHAR(255) NOT NULL,
    position INTEGER NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_checklist_id_user UNIQUE (id, user_id),

    FOREIGN KEY (task_id, user_id)
        REFERENCES tasks(id, user_id)
        ON DELETE CASCADE
);


-- ==========================================
-- 7. CHECKLIST_ITEMS
-- Элементы чек-листов
-- ==========================================

CREATE TABLE checklist_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,
    checklist_id UUID NOT NULL,

    content VARCHAR(500) NOT NULL,

    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    position INTEGER NOT NULL DEFAULT 0,

    completed_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (checklist_id, user_id)
        REFERENCES checklists(id, user_id)
        ON DELETE CASCADE
);

CREATE INDEX idx_checklist_items_checklist_id
    ON checklist_items(checklist_id);


-- ==========================================
-- 8. EVENTS
-- Календарные события
-- ==========================================

CREATE TABLE events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL REFERENCES users(id)
        ON DELETE CASCADE,

    title VARCHAR(255) NOT NULL,
    description TEXT,

    location VARCHAR(255),
    color VARCHAR(30),

    start_at TIMESTAMPTZ NOT NULL,
    end_at TIMESTAMPTZ NOT NULL,

    recurrence_rule TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_event_time
        CHECK (end_at > start_at),

    CONSTRAINT uq_event_id_user UNIQUE (id, user_id)
);

CREATE INDEX idx_events_user_start
    ON events(user_id, start_at);

CREATE INDEX idx_events_user_end
    ON events(user_id, end_at);


-- ==========================================
-- 9. POMODORO_SESSIONS
-- Сессии Pomodoro
-- ==========================================

CREATE TABLE pomodoro_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL REFERENCES users(id)
        ON DELETE CASCADE,

    task_id UUID,

    status VARCHAR(20) NOT NULL DEFAULT 'RUNNING'
        CHECK (status IN (
            'RUNNING',
            'PAUSED',
            'COMPLETED',
            'CANCELLED'
        )),

    started_at TIMESTAMPTZ NOT NULL,
    paused_at TIMESTAMPTZ,
    ended_at TIMESTAMPTZ,

    planned_work_seconds INTEGER NOT NULL DEFAULT 1500
        CHECK (planned_work_seconds > 0),

    planned_break_seconds INTEGER NOT NULL DEFAULT 300
        CHECK (planned_break_seconds >= 0),

    actual_work_seconds INTEGER NOT NULL DEFAULT 0
        CHECK (actual_work_seconds >= 0),

    actual_break_seconds INTEGER NOT NULL DEFAULT 0
        CHECK (actual_break_seconds >= 0),

    save_partial_result BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (task_id, user_id)
        REFERENCES tasks(id, user_id)
        ON DELETE SET NULL (task_id)
);

CREATE INDEX idx_pomodoro_user_id
    ON pomodoro_sessions(user_id);

CREATE INDEX idx_pomodoro_started_at
    ON pomodoro_sessions(user_id, started_at);


-- ==========================================
-- 10. TELEGRAM_ACCOUNTS
-- Привязанные Telegram-аккаунты
-- ==========================================

CREATE TABLE telegram_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL UNIQUE REFERENCES users(id)
        ON DELETE CASCADE,

    telegram_user_id BIGINT NOT NULL UNIQUE,
    chat_id BIGINT NOT NULL,

    username VARCHAR(100),

    linked_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- ==========================================
-- 11. NOTIFICATIONS
-- Уведомления
-- ==========================================

CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL REFERENCES users(id)
        ON DELETE CASCADE,

    task_id UUID,
    event_id UUID,

    type VARCHAR(50) NOT NULL,

    channel VARCHAR(20) NOT NULL DEFAULT 'TELEGRAM'
        CHECK (channel IN (
            'TELEGRAM',
            'PUSH'
        )),

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'SENT',
            'FAILED',
            'CANCELLED'
        )),

    scheduled_at TIMESTAMPTZ NOT NULL,
    sent_at TIMESTAMPTZ,

    error_message TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_notification_target
        CHECK (task_id IS NULL OR event_id IS NULL),

    FOREIGN KEY (task_id, user_id)
        REFERENCES tasks(id, user_id)
        ON DELETE CASCADE,

    FOREIGN KEY (event_id, user_id)
        REFERENCES events(id, user_id)
        ON DELETE CASCADE
);

CREATE INDEX idx_notifications_scheduled
    ON notifications(status, scheduled_at);

CREATE INDEX idx_notifications_user
    ON notifications(user_id);


-- ==========================================
-- 12. NOTIFICATION_SETTINGS
-- Настройки уведомлений пользователя
-- ==========================================

CREATE TABLE notification_settings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL UNIQUE REFERENCES users(id)
        ON DELETE CASCADE,

    notify_new_tasks BOOLEAN NOT NULL DEFAULT TRUE,
    notify_deadlines BOOLEAN NOT NULL DEFAULT TRUE,
    notify_completed_tasks BOOLEAN NOT NULL DEFAULT TRUE,
    notify_rescheduled_tasks BOOLEAN NOT NULL DEFAULT TRUE,
    notify_events BOOLEAN NOT NULL DEFAULT TRUE,
    notify_rest BOOLEAN NOT NULL DEFAULT TRUE,

    deadline_24h BOOLEAN NOT NULL DEFAULT TRUE,
    deadline_1h BOOLEAN NOT NULL DEFAULT TRUE,
    deadline_15m BOOLEAN NOT NULL DEFAULT TRUE,

    quiet_hours_start TIME,
    quiet_hours_end TIME,

    max_notifications_per_day INTEGER NOT NULL DEFAULT 20
        CHECK (max_notifications_per_day > 0),

    use_24_hour_format BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_quiet_hours
        CHECK (
            (quiet_hours_start IS NULL AND quiet_hours_end IS NULL)
            OR
            (quiet_hours_start IS NOT NULL AND quiet_hours_end IS NOT NULL)
        )
);

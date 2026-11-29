-- Schema inicial do Kodora no PostgreSQL (espelhando o mapeamento do KodoraDbContext).

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL,
    password_hash TEXT NOT NULL,
    age INTEGER NOT NULL CHECK (age BETWEEN 10 AND 110),
    occupation VARCHAR(40) NOT NULL,
    occupation_detail VARCHAR(120) NULL,
    discovery_source VARCHAR(40) NOT NULL,
    tech_area VARCHAR(40) NOT NULL,
    target_language VARCHAR(40) NOT NULL,
    language_level VARCHAR(40) NOT NULL,
    learning_goal VARCHAR(40) NOT NULL,
    daily_study_minutes INTEGER NOT NULL CHECK (daily_study_minutes > 0),
    total_xp INTEGER NOT NULL DEFAULT 0,
    streak_days INTEGER NOT NULL DEFAULT 0,
    last_study_date_utc DATE NULL,
    created_at_utc TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at_utc TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_users_email ON users (email);

CREATE TABLE IF NOT EXISTS completed_lessons (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    language VARCHAR(40) NOT NULL,
    lesson_id VARCHAR(80) NOT NULL,
    xp_earned INTEGER NOT NULL CHECK (xp_earned > 0),
    accuracy_percent INTEGER NOT NULL CHECK (accuracy_percent BETWEEN 0 AND 100),
    completed_at_utc TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_completed_lessons_user_lesson
    ON completed_lessons (user_id, lesson_id);

CREATE TABLE IF NOT EXISTS daily_study_activities (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    study_date DATE NOT NULL,
    lessons_completed INTEGER NOT NULL DEFAULT 0,
    xp_earned INTEGER NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_daily_study_activities_user_date
    ON daily_study_activities (user_id, study_date);

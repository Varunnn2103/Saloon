ALTER TABLE IF EXISTS saloon
    ADD COLUMN IF NOT EXISTS timezone varchar(255) NOT NULL DEFAULT 'UTC',
    ADD COLUMN IF NOT EXISTS is_active boolean NOT NULL DEFAULT true,
    ADD COLUMN IF NOT EXISTS description varchar(255),
    ADD COLUMN IF NOT EXISTS min_notice_minutes integer NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS max_days_ahead integer NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS cancellation_window_hours integer NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS buffer_minutes integer NOT NULL DEFAULT 0;

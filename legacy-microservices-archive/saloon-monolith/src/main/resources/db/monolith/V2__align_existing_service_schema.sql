-- Version 2 follows the legacy services' per-database V1 migrations.
ALTER TABLE IF EXISTS saloon_users
    ADD COLUMN IF NOT EXISTS is_active boolean NOT NULL DEFAULT true;

ALTER TABLE IF EXISTS saloon
    ADD COLUMN IF NOT EXISTS timezone varchar(255) NOT NULL DEFAULT 'UTC',
    ADD COLUMN IF NOT EXISTS is_active boolean NOT NULL DEFAULT true,
    ADD COLUMN IF NOT EXISTS description varchar(255),
    ADD COLUMN IF NOT EXISTS min_notice_minutes integer NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS max_days_ahead integer NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS cancellation_window_hours integer NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS buffer_minutes integer NOT NULL DEFAULT 0;

DO $$
BEGIN
    IF to_regclass('booking') IS NOT NULL
       AND EXISTS (
           SELECT 1 FROM information_schema.columns
           WHERE table_schema = current_schema()
             AND table_name = 'booking'
             AND column_name = 'strat_time'
       )
       AND NOT EXISTS (
           SELECT 1 FROM information_schema.columns
           WHERE table_schema = current_schema()
             AND table_name = 'booking'
             AND column_name = 'start_time'
       ) THEN
        ALTER TABLE booking RENAME COLUMN strat_time TO start_time;
    ELSIF to_regclass('booking') IS NOT NULL
       AND EXISTS (
           SELECT 1 FROM information_schema.columns
           WHERE table_schema = current_schema()
             AND table_name = 'booking'
             AND column_name = 'strat_time'
       )
       AND EXISTS (
           SELECT 1 FROM information_schema.columns
           WHERE table_schema = current_schema()
             AND table_name = 'booking'
             AND column_name = 'start_time'
       ) THEN
        UPDATE booking SET start_time = COALESCE(start_time, strat_time);
    END IF;
END $$;

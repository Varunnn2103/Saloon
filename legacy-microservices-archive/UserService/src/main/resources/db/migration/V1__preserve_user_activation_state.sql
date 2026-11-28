ALTER TABLE IF EXISTS saloon_users
    ADD COLUMN IF NOT EXISTS is_active boolean NOT NULL DEFAULT true;

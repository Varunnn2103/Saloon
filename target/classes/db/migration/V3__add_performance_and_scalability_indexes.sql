-- ─────────────────────────────────────────────────────────────────────────────
-- V3: Add High-Traffic Performance & Scalability Indexes
-- ─────────────────────────────────────────────────────────────────────────────

-- ── 1. Booking Indexes ────────────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_booking_saloon_time
    ON booking (saloon_id, start_time, end_time);

CREATE INDEX IF NOT EXISTS idx_booking_saloon_status
    ON booking (saloon_id, status);

CREATE INDEX IF NOT EXISTS idx_booking_customer
    ON booking (customer_id);

CREATE INDEX IF NOT EXISTS idx_booking_service_ids_booking
    ON booking_service_ids (booking_id);

CREATE INDEX IF NOT EXISTS idx_booking_service_ids_service
    ON booking_service_ids (service_id);

-- ── 2. Saloon Indexes ─────────────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_saloon_owner
    ON saloon (owner_id);

CREATE INDEX IF NOT EXISTS idx_saloon_city
    ON saloon (city);

CREATE INDEX IF NOT EXISTS idx_saloon_active
    ON saloon (is_active);

-- ── 3. Category & Service Offering Indexes ────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_category_saloon
    ON category (saloon_id);

CREATE INDEX IF NOT EXISTS idx_service_offering_saloon
    ON service_offering (saloon_id);

CREATE INDEX IF NOT EXISTS idx_service_offering_category
    ON service_offering (category_id);

-- ── 4. User Indexes ───────────────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_saloon_users_email
    ON saloon_users (email);

CREATE INDEX IF NOT EXISTS idx_saloon_users_username
    ON saloon_users (username);

-- ── 5. Payment Order Indexes ──────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_payment_order_booking
    ON payment_order (booking_id);

CREATE INDEX IF NOT EXISTS idx_payment_order_user
    ON payment_order (user_id);

CREATE INDEX IF NOT EXISTS idx_payment_order_saloon
    ON payment_order (saloon_id);

CREATE INDEX IF NOT EXISTS idx_payment_order_link
    ON payment_order (payment_link_id);

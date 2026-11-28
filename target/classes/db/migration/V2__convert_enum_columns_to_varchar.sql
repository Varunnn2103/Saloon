-- ─────────────────────────────────────────────────────────────────────────────
-- V2: Convert integer-ordinal enum columns to VARCHAR string values
-- ─────────────────────────────────────────────────────────────────────────────

-- ── 1. booking.status ────────────────────────────────────────────────────────
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name   = 'booking'
          AND column_name  = 'status'
          AND data_type    IN ('integer','smallint','tinyint','int2','int4','int8')
    ) THEN
        -- Drop the old constraint that forces integer values
ALTER TABLE booking DROP CONSTRAINT IF EXISTS booking_status_check;

-- Alter column type safely
ALTER TABLE booking
ALTER COLUMN status TYPE VARCHAR(255)
            USING CASE status::integer
                WHEN 0 THEN 'PENDING'
                WHEN 1 THEN 'CONFIRMED'
                WHEN 2 THEN 'CANCELLED'
                WHEN 3 THEN 'COMPLETED'
                ELSE        'PENDING'
END;

        -- Add the brand new varchar-friendly check constraint
ALTER TABLE booking
    ADD CONSTRAINT booking_status_check
        CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED'));
END IF;
END $$;

-- ── 2. payment_order.status ──────────────────────────────────────────────────
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name   = 'payment_order'
          AND column_name  = 'status'
          AND data_type    IN ('integer','smallint','tinyint','int2','int4','int8')
    ) THEN
        -- Drop old integer constraints if they exist
ALTER TABLE payment_order DROP CONSTRAINT IF EXISTS payment_order_status_check;

-- Alter column type
ALTER TABLE payment_order
ALTER COLUMN status TYPE VARCHAR(255)
            USING CASE status::integer
                WHEN 0 THEN 'PENDING'
                WHEN 1 THEN 'SUCCESS'
                WHEN 2 THEN 'FAILED'
                ELSE        'PENDING'
END;

        -- Add new string check constraint
ALTER TABLE payment_order
    ADD CONSTRAINT payment_order_status_check
        CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED'));
END IF;
END $$;

-- ── 3. payment_order.payment_method ─────────────────────────────────────────
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name   = 'payment_order'
          AND column_name  = 'payment_method'
          AND data_type    IN ('integer','smallint','tinyint','int2','int4','int8')
    ) THEN
        -- Drop old integer constraints if they exist
ALTER TABLE payment_order DROP CONSTRAINT IF EXISTS payment_order_payment_method_check;

-- Alter column type
ALTER TABLE payment_order
ALTER COLUMN payment_method TYPE VARCHAR(255)
            USING CASE payment_method::integer
                WHEN 0 THEN 'RAZORPAY'
                WHEN 1 THEN 'STRIPE'
                ELSE        'RAZORPAY'
END;

        -- Add new string check constraint
ALTER TABLE payment_order
    ADD CONSTRAINT payment_order_payment_method_check
        CHECK (payment_method IN ('RAZORPAY', 'STRIPE'));
END IF;
END $$;

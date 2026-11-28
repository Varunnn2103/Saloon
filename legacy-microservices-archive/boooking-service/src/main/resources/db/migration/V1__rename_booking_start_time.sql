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

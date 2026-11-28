-- =============================================================================
-- SQL Provisioning Guide: Salon Owners, Studios, & Service Catalog
-- =============================================================================
-- Since owners and salons are provisioned directly in the database rather than
-- via in-app self-registration, execute the following queries in your PostgreSQL
-- database (e.g. Supabase, AWS RDS, or local Postgres).
--
-- Note on Password Hashing:
-- Passwords in saloon_users MUST be stored as BCrypt hashes.
-- Example: '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi' corresponds to 'Password123!'
-- =============================================================================

BEGIN;

-- 1. Insert New Salon Owner Account
INSERT INTO saloon_users (
    username,
    password,
    full_name,
    email,
    phone,
    role,
    is_active,
    create_at,
    update_at
) VALUES (
    'manhattan.owner',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', -- BCrypt hash for 'Password123!'
    'Marcus Vance',
    'marcus@manhattanluxury.com',
    '+12125550199',
    'OWNER',
    true,
    NOW(),
    NOW()
);

-- 2. Insert Salon Studio for the Owner
INSERT INTO saloon (
    name,
    address,
    phone_number,
    email,
    city,
    owner_id,
    open_time,
    close_time,
    timezone,
    is_active,
    description,
    min_notice_minutes,
    max_days_ahead,
    cancellation_window_hours,
    buffer_minutes
) VALUES (
    'Manhattan Atelier Studio',
    '742 Broadway, Floor 4',
    '+12125550199',
    'contact@manhattanluxury.com',
    'New York',
    (SELECT id FROM saloon_users WHERE username = 'manhattan.owner'),
    '09:00:00',
    '20:00:00',
    'UTC',
    true,
    'Luxury bespoke hair design, coloring, and holistic wellness treatments.',
    60,
    30,
    24,
    15
);

-- 3. Insert Service Categories
INSERT INTO category (name, saloon_id)
VALUES 
    ('Hair Styling & Cuts', (SELECT id FROM saloon WHERE name = 'Manhattan Atelier Studio')),
    ('Color & Highlights', (SELECT id FROM saloon WHERE name = 'Manhattan Atelier Studio')),
    ('Facial Treatments', (SELECT id FROM saloon WHERE name = 'Manhattan Atelier Studio'));

-- 4. Insert Service Offerings
INSERT INTO service_offering (name, description, price, duration, saloon_id, category_id)
VALUES 
    (
        'Signature Precision Haircut',
        'Includes consultation, luxury shampoo, scalp massage, custom cut, and blowout.',
        950,
        45,
        (SELECT id FROM saloon WHERE name = 'Manhattan Atelier Studio'),
        (SELECT id FROM category WHERE name = 'Hair Styling & Cuts' AND saloon_id = (SELECT id FROM saloon WHERE name = 'Manhattan Atelier Studio') LIMIT 1)
    ),
    (
        'Balayage & Gloss Finish',
        'Hand-painted dimensional highlights finished with custom toning gloss.',
        2200,
        90,
        (SELECT id FROM saloon WHERE name = 'Manhattan Atelier Studio'),
        (SELECT id FROM category WHERE name = 'Color & Highlights' AND saloon_id = (SELECT id FROM saloon WHERE name = 'Manhattan Atelier Studio') LIMIT 1)
    ),
    (
        'Hydra-Glow Facial Therapy',
        'Deep pore cleanse, enzyme exfoliation, hydration infusion, and LED therapy.',
        1500,
        60,
        (SELECT id FROM saloon WHERE name = 'Manhattan Atelier Studio'),
        (SELECT id FROM category WHERE name = 'Facial Treatments' AND saloon_id = (SELECT id FROM saloon WHERE name = 'Manhattan Atelier Studio') LIMIT 1)
    );

COMMIT;

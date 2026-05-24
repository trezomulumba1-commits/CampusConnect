-- =======================================================================================
-- CAVENDISH UNIVERSITY ZAMBIA (CUZ) - MASTER DATA SEED
-- Paste this entire block into the Supabase SQL Editor and click RUN.
-- =======================================================================================

-- 1. SCHEMA REFRESH
ALTER TABLE public.announcements ADD COLUMN IF NOT EXISTS image_url TEXT;
ALTER TABLE public.events ADD COLUMN IF NOT EXISTS image_url TEXT;
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS avatar_url TEXT;

DROP TABLE IF EXISTS public.marketplace_items;
CREATE TABLE public.marketplace_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    price DOUBLE PRECISION NOT NULL,
    category TEXT NOT NULL,
    condition TEXT NOT NULL,
    image_url TEXT,
    description TEXT,
    is_approved BOOLEAN DEFAULT TRUE,
    seller_id TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now())
);

-- Force disable RLS for testing
ALTER TABLE public.announcements DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.events DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.marketplace_items DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.profiles DISABLE ROW LEVEL SECURITY;

-- 2. INJECT COMPREHENSIVE DATA
DO $$
DECLARE
    now_ms BIGINT := (extract(epoch from now()) * 1000)::BIGINT;
BEGIN
    DELETE FROM public.announcements;
    DELETE FROM public.events;
    DELETE FROM public.marketplace_items;

    -- CUZ Announcements
    INSERT INTO public.announcements (title, message, source, date_posted, image_url, is_global) VALUES
    ('CUZ Freshers Ball 2026', 'The biggest welcome party for all new students at Cavendish University Zambia! Come and meet your fellow students and the Guild Council.', 'Guild Council', now_ms, 'https://images.unsplash.com/photo-1514525253361-bee1d3d2f972?auto=format&fit=crop&q=80&w=1000', TRUE),
    ('Lusaka Campus Wi-Fi Upgrade', 'We have boosted the Wi-Fi signal in all lecture halls. Students can now access high-speed internet using their student portals.', 'IT Services', now_ms - 3600000, 'https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&q=80&w=1000', TRUE),
    ('New Library Resources', 'We have added 500+ new digital journals to our e-library. Access them via the student portal under the Research tab.', 'CUZ Library', now_ms - 86400000, 'https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&q=80&w=1000', TRUE),
    ('Shuttle Service Schedule', 'The student shuttle between the main campus and the dormitories has been updated. Check the new times pinned in the student center.', 'Administration', now_ms - 172800000, 'https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?auto=format&fit=crop&q=80&w=1000', TRUE);

    -- CUZ Events
    INSERT INTO public.events (title, description, location, organizer, date_posted, date, time, image_url, is_global) VALUES
    ('CUZ Tech Hackathon', 'A 24-hour coding challenge for all engineering and IT students. Build something amazing and win great prizes!', 'Lusaka IT Lab', 'Tech Society', now_ms - 5000, 'Next Friday', '09:00 AM', 'https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&q=80&w=1000', TRUE),
    ('Annual Sports Day', 'Join us for a day of athletics, football, and fun competition at the CUZ sports grounds.', 'CUZ Sports Field', 'Sports Dept', now_ms - 100000, 'July 28', '08:00 AM', 'https://images.unsplash.com/photo-1530549387631-f535c769b90c?auto=format&fit=crop&q=80&w=1000', TRUE),
    ('Law Society Moot Court', 'Witness our law students in action as they compete in the annual moot court competition.', 'Main Auditorium', 'Law Faculty', now_ms - 500000, 'August 12', '14:00 PM', 'https://images.unsplash.com/photo-1589829545856-d10d557cf95f?auto=format&fit=crop&q=80&w=1000', TRUE);

    -- Marketplace (CampusTrade)
    INSERT INTO public.marketplace_items (title, price, category, condition, description, image_url, is_approved) VALUES
    ('MacBook Air - Gold', 9500.0, 'Electronics', 'Like New', 'Excellent condition, perfect for any student. Comes with all accessories.', 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?auto=format&fit=crop&q=80&w=1000', TRUE),
    ('Official CUZ Hoodie', 300.0, 'Clothing', 'New', 'Medium size, navy blue with silver embroidery. Very warm.', 'https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&q=80&w=1000', TRUE),
    ('Business Law 4th Ed.', 200.0, 'Books', 'Good', 'Required textbook for the Law department. Minimal highlighting.', 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&q=80&w=1000', TRUE),
    ('Sony WH-1000XM4', 1500.0, 'Electronics', 'Open Box', 'Best noise-canceling headphones for studying in busy halls.', 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&q=80&w=1000', TRUE);

    -- Demo Profiles
    INSERT INTO public.profiles (id, full_name, initials, student_number, faculty, role, avatar_url) VALUES
    ('00000000-0000-0000-0000-000000000001', 'Treasure K.', 'TK', 'CUZ1234', 'Engineering', 'student', 'https://images.unsplash.com/photo-1531123897727-8f129e16f8ec?auto=format&fit=crop&q=80&w=500'),
    ('00000000-0000-0000-0000-000000000002', 'Sarah M.', 'SM', 'CUZ5678', 'Law', 'student', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&q=80&w=500');

END $$;

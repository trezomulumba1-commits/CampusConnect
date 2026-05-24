-- =======================================================================================
-- CAVENDISH UNIVERSITY ZAMBIA (CUZ) - REAL DATA SEED
-- Paste this entire block into the Supabase SQL Editor and click RUN.
-- This will update your schema and add real, high-quality Zambia campus content.
-- =======================================================================================

-- 1. UPDATE SCHEMA (Support Images & Profile Avatars)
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

-- Force disable RLS for public testing
ALTER TABLE public.announcements DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.events DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.marketplace_items DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.profiles DISABLE ROW LEVEL SECURITY;

-- 2. INJECT REAL CAVENDISH ZAMBIA DATA
DO $$
DECLARE
    now_ms BIGINT := (extract(epoch from now()) * 1000)::BIGINT;
BEGIN
    -- Clear old test data
    DELETE FROM public.announcements;
    DELETE FROM public.events;
    DELETE FROM public.marketplace_items;

    -- CUZ Announcements
    INSERT INTO public.announcements (title, message, source, date_posted, image_url) VALUES
    ('CUZ Freshers Ball 2026', 'Welcome to Cavendish University Zambia! Join us this Friday for the biggest welcome party of the year. Let''s celebrate the new semester together!', 'Guild Council', now_ms, 'https://images.unsplash.com/photo-1514525253361-bee1d3d2f972?auto=format&fit=crop&q=80&w=1000'),
    ('Lusaka Campus Wi-Fi Upgrade', 'We have completed the high-speed fiber installation at the Lusaka main campus. Better connectivity for all students in the library and labs.', 'IT Services', now_ms - 3600000, 'https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&q=80&w=1000'),
    ('Exam Registration Deadline', 'A final reminder that all students must register for their end-of-semester exams by the 15th of next month.', 'Academic Registrar', now_ms - 7200000, 'https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&q=80&w=1000');

    -- CUZ Events
    INSERT INTO public.events (title, description, location, organizer, date_posted, date, time, image_url) VALUES
    ('Annual Gala Dinner 2026', 'An elegant evening of networking and celebration with CUZ staff and alumni.', 'Lusaka InterContinental', 'CUZ Administration', now_ms - 2000, 'July 20', '18:30 PM', 'https://images.unsplash.com/photo-1511795409834-ef04bbd61622?auto=format&fit=crop&q=80&w=1000'),
    ('Graduation Ceremony', 'Honoring the achievement of our CUZ graduates. Success through Knowledge.', 'Main Campus Grounds', 'Registrar Office', now_ms - 86400000, 'August 5', '09:00 AM', 'https://images.unsplash.com/photo-1523050335456-c7bb740e1a14?auto=format&fit=crop&q=80&w=1000');

    -- Marketplace (CampusTrade)
    INSERT INTO public.marketplace_items (title, price, category, condition, description, image_url, is_approved) VALUES
    ('Laptop - Student Deal', 8500.0, 'Electronics', 'Like New', 'MacBook Air M1. Perfect for Law or Business students. Used for 6 months.', 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?auto=format&fit=crop&q=80&w=1000', TRUE),
    ('CUZ Branded Hoodie', 250.0, 'Clothing', 'New', 'Official Cavendish University Zambia hoodie. Large size, very comfortable.', 'https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&q=80&w=1000', TRUE),
    ('Business Law Textbook', 150.0, 'Books', 'Gently Used', 'Essential for Year 1 Business students. Original copy.', 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&q=80&w=1000', TRUE);

    -- Update existing profile to have a professional image (Optional: matches user session if they run it)
    -- UPDATE public.profiles SET avatar_url = 'https://images.unsplash.com/photo-1531123897727-8f129e16f8ec?auto=format&fit=crop&q=80&w=500' WHERE id = (select auth.uid());

END $$;

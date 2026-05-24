-- =======================================================================================
-- CAVENDISH UNIVERSITY UGANDA (CUU) - REAL DATA SEED
-- Paste this entire block into the Supabase SQL Editor and click RUN.
-- This will update your schema and add real, high-quality Cavendish content.
-- =======================================================================================

-- 1. UPDATE SCHEMA (Add Image Support)
ALTER TABLE public.announcements ADD COLUMN IF NOT EXISTS image_url TEXT;
ALTER TABLE public.events ADD COLUMN IF NOT EXISTS image_url TEXT;

-- 2. CREATE MARKETPLACE TABLE (CampusTrade)
CREATE TABLE IF NOT EXISTS public.marketplace_items (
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

-- Disable firewalls for testing
ALTER TABLE public.marketplace_items DISABLE ROW LEVEL SECURITY;

-- 3. INJECT REAL CAVENDISH DATA
DO $$
DECLARE
    now_ms BIGINT := (extract(epoch from now()) * 1000)::BIGINT;
BEGIN
    -- Clear old test data to make room for Cavendish content
    DELETE FROM public.announcements;
    DELETE FROM public.events;
    DELETE FROM public.marketplace_items;

    -- Announcements
    INSERT INTO public.announcements (title, message, source, date_posted, image_url) VALUES
    ('CUU Freshers Ball 2026', 'Welcome to the Cavendish family! Join us this Friday for the biggest party of the semester at the Ssemwogerere plaza. Success through Knowledge, Party through Music!', 'Guild Council', now_ms, 'https://images.unsplash.com/photo-1514525253361-bee1d3d2f972?auto=format&fit=crop&q=80&w=1000'),
    ('New Computer Lab in Ssemwogerere', 'The state-of-the-art lab on the 3rd floor is now open for all IT and Engineering students. High-speed fiber internet and new Workstations installed.', 'Faculty of Science', now_ms - 3600000, 'https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&q=80&w=1000'),
    ('Main Library Extended Hours', 'During the exam period, the Ggaba Main Campus library will remain open until 10:00 PM on weekdays.', 'Library Services', now_ms - 7200000, 'https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&q=80&w=1000');

    -- Events
    INSERT INTO public.events (title, description, location, organizer, date_posted, date, time, image_url) VALUES
    ('Law Society Annual Dinner', 'An elegant evening of networking and celebration with Uganda''s top legal minds. All law students are encouraged to attend.', 'Sheraton Hotel Kampala', 'Law Society', now_ms - 2000, 'Next Saturday', '19:00 PM', 'https://images.unsplash.com/photo-1511795409834-ef04bbd61622?auto=format&fit=crop&q=80&w=1000'),
    ('CUU Graduation Ceremony', 'Celebrating the Class of 2026. Join us at the Ggaba Main Campus for this momentous occasion as we send off our graduates.', 'Ggaba Main Campus', 'Registrar Office', now_ms - 86400000, 'July 15', '08:00 AM', 'https://images.unsplash.com/photo-1523050335456-c7bb740e1a14?auto=format&fit=crop&q=80&w=1000'),
    ('CUU Marathon 2026', 'Run for a cause! Join the annual CUU marathon to raise funds for student scholarships. Route starts from Ggaba campus.', 'Ggaba/Ssemwogerere', 'Athletics Dept', now_ms - 172800000, 'Sunday', '06:30 AM', 'https://images.unsplash.com/photo-1530549387631-f535c769b90c?auto=format&fit=crop&q=80&w=1000');

    -- Marketplace (CampusTrade)
    INSERT INTO public.marketplace_items (title, price, category, condition, description, image_url) VALUES
    ('MacBook Pro M2 - Student Deal', 1200000.0, 'Electronics', 'Like New', 'Used for 1 semester. Perfect for Law or IT students. Comes with charger.', 'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?auto=format&fit=crop&q=80&w=1000'),
    ('Corporate Law Textbook', 45000.0, 'Books', 'Gently Used', 'Original copy, minimal highlighting. Essential for Year 2 students.', 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&q=80&w=1000'),
    ('Studio Headphones (Sony)', 85000.0, 'Electronics', 'New', 'Noise-canceling headphones, great for studying in the library.', 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&q=80&w=1000'),
    ('University Branded Hoodie', 30000.0, 'Clothing', 'Good', 'Official Cavendish hoodie, size Medium. Very warm.', 'https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&q=80&w=1000');

END $$;

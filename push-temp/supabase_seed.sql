-- =======================================================================================
-- CAMPUS CONNECT: AUTOMATED DATABASE GENERATOR
-- Paste this entire block into the Supabase SQL Editor and click RUN.
-- It will perfectly construct your tables, inject massive amounts of data,
-- and set up an automatic 24-hour self-destruct trigger.
-- =======================================================================================

-- 1. CONSTRUCT THE POST TABLES
CREATE TABLE IF NOT EXISTS public.announcements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    message TEXT NOT NULL,
    source TEXT NOT NULL,
    date_posted BIGINT NOT NULL,
    target_faculty TEXT,
    target_year INT,
    is_global BOOLEAN DEFAULT TRUE,
    course_id TEXT
);

CREATE TABLE IF NOT EXISTS public.events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    location TEXT NOT NULL,
    organizer TEXT NOT NULL,
    date_posted BIGINT,
    date TEXT,
    time TEXT,
    target_faculty TEXT,
    target_year INT,
    is_global BOOLEAN DEFAULT TRUE,
    course_id TEXT
);

-- Disable firewalls for testing
ALTER TABLE public.announcements DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.events DISABLE ROW LEVEL SECURITY;

-- 2. CREATE THE 24-HOUR SELF-DESTRUCT MECHANISM
-- (This runs automatically in the background to purge posts older than 24 hours)
CREATE OR REPLACE FUNCTION purge_24h_posts() RETURNS trigger AS $$
BEGIN
  -- 86,400,000 milliseconds = 24 hours
  DELETE FROM public.announcements WHERE date_posted < (extract(epoch from now()) * 1000) - 86400000;
  DELETE FROM public.events WHERE date_posted < (extract(epoch from now()) * 1000) - 86400000;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_purge_announcements ON public.announcements;
CREATE TRIGGER trigger_purge_announcements
AFTER INSERT ON public.announcements
FOR EACH STATEMENT EXECUTE FUNCTION purge_24h_posts();

DROP TRIGGER IF EXISTS trigger_purge_events ON public.events;
CREATE TRIGGER trigger_purge_events
AFTER INSERT ON public.events
FOR EACH STATEMENT EXECUTE FUNCTION purge_24h_posts();


-- 3. INJECT MASSIVE DATA (Using calculated timestamps so they show up *fresh*)
DO $$
DECLARE
    now_ms BIGINT := (extract(epoch from now()) * 1000)::BIGINT;
BEGIN
    INSERT INTO public.announcements (title, message, source, date_posted, is_global) VALUES
    ('Welcome to the Live Network', 'The CampusConnect feed is officially connected to Supabase PostgreSQL.', 'Admin', now_ms - 1000, true),
    ('Network Outage Imminent', 'Scheduled maintenance at midnight. Wi-Fi will be unstable in dorms.', 'IT Services', now_ms - 500000, true),
    ('Library Fines Forgiven', 'Return any books this week with no late fees attached.', 'Library', now_ms - 1500000, true),
    ('Free Coffee at Student Hub', 'First 100 students get free iced coffee. Bring your virtual ID.', 'Student Union', now_ms - 3600000, true),
    ('Midterms Schedule Released', 'Official midterms calendar is now pinned to your faculty dashboard.', 'Registrar', now_ms - 7200000, true),
    ('Parking Lot B Closed', 'Do not park in Lot B tomorrow due to heavy construction machinery.', 'Campus Security', now_ms - 8000000, true),
    ('Exam Guidelines', 'A reminder that smartwatches are strictly banned from examination halls.', 'Exam Board', now_ms - 12000000, true),
    ('Flu Vaccines Available', 'Walk-in clinics open until 5pm today at the Health Center.', 'Health Services', now_ms - 20000000, true),
    ('Guest Lecture: Elon', 'Special AI presentation via satellite link at the main auditorium.', 'CS Faculty', now_ms - 24000000, true),
    ('Lost AirPods', 'Found a pair of AirPods in Hall 3. Claim them at security desk.', 'Lost & Found', now_ms - 30000000, true);

    INSERT INTO public.events (title, description, location, organizer, date_posted, date, time, is_global) VALUES
    ('Hackathon 2026', '36 hours of coding. Free food. Massive prizes.', 'Innovation Lab', 'Tech Club', now_ms - 2000, 'Tomorrow', '09:00 AM', true),
    ('Varsity Football Finals', 'Our team faces the defending champions in the central stadium.', 'Main Stadium', 'Athletics', now_ms - 600000, 'Saturday', '18:00 PM', true),
    ('Career Fair', 'Meet recruiters from top tech, finance, and medical firms.', 'Grand Hall', 'Career Center', now_ms - 2500000, 'Next Week', '10:00 AM', true),
    ('Midnight Pitch Deck', 'Pitch your wildest startup ideas. Judges include local angel investors.', 'Business Hub', 'Startup Society', now_ms - 4000000, 'Friday', '23:00 PM', true),
    ('Acoustic Night', 'Live music, poetry reading, and open mic.', 'Student Cafe', 'Arts Union', now_ms - 5500000, 'Tonight', '20:00 PM', true),
    ('Yoga Under the Stars', 'Bring your mat and relax before finals start.', 'North Lawn', 'Wellness Club', now_ms - 9000000, 'Sunday', '19:30 PM', true),
    ('Robotics Showcase', 'Battle-bots tournament and drone racing by engineering undergrads.', 'Engineering Wing', 'Robotics Team', now_ms - 15000000, 'Thursday', '14:00 PM', true),
    ('International Food Fest', 'Sample dishes cooked by over 40 international student organizations.', 'The Quad', 'Global Students', now_ms - 25000000, 'Wednesday', '12:00 PM', true);

END $$;

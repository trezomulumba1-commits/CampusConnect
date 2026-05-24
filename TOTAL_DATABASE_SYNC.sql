-- =======================================================================================
-- CAMPUS CONNECT: TOTAL DATABASE SYNCHRONIZATION (MASTER SCRIPT)
-- Paste this entire block into the Supabase SQL Editor and click RUN.
-- This script handles Profiles, Marketplace, Security, Elections, and Health.
-- =======================================================================================

-- 1. CORE IDENTITY SYSTEM
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID REFERENCES auth.users ON DELETE CASCADE PRIMARY KEY,
    full_name TEXT,
    initials TEXT,
    student_number TEXT,
    faculty TEXT,
    year INT,
    semester INT,
    gender TEXT,
    graduation_age TEXT,
    bio TEXT,
    interests TEXT[],
    role TEXT DEFAULT 'student', -- 'student', 'admin', 'staff'
    avatar_url TEXT,
    is_verified_seller BOOLEAN DEFAULT FALSE,
    verification_status TEXT DEFAULT 'none', -- 'none', 'pending', 'verified', 'rejected'
    id_card_url TEXT,
    nrc_url TEXT,
    verification_notes TEXT,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- Trigger to create profile on signup
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS trigger AS $$
BEGIN
  INSERT INTO public.profiles (id, full_name, initials, student_number)
  VALUES (
    new.id, 
    new.raw_user_meta_data->>'full_name', 
    new.raw_user_meta_data->>'initials', 
    new.raw_user_meta_data->>'student_number'
  );
  RETURN new;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- 2. VERIFIED MARKETPLACE (CAMPUS TRADE)
CREATE TABLE IF NOT EXISTS public.marketplace_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    seller_id UUID REFERENCES auth.users ON DELETE CASCADE,
    title TEXT NOT NULL,
    description TEXT,
    price DECIMAL(10,2),
    category TEXT, -- 'Electronics', 'Books', 'Clothing', 'Furniture', 'Other'
    condition TEXT, -- 'New', 'Like New', 'Gently Used', 'Fair'
    image_url TEXT,
    is_sold BOOLEAN DEFAULT FALSE,
    is_approved BOOLEAN DEFAULT FALSE, -- Moderation check
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 3. COMMUNICATION (ANNOUNCEMENTS & EVENTS)
CREATE TABLE IF NOT EXISTS public.announcements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    message TEXT NOT NULL,
    source TEXT NOT NULL,
    date_posted BIGINT NOT NULL,
    image_url TEXT,
    is_global BOOLEAN DEFAULT TRUE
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
    image_url TEXT,
    is_global BOOLEAN DEFAULT TRUE
);

-- 4. SECURITY & RED ALERT SOS
CREATE TABLE IF NOT EXISTS public.security_alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users ON DELETE CASCADE,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    status TEXT DEFAULT 'Active', -- 'Active', 'Responding', 'Resolved'
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 5. ELECTION HUB
CREATE TABLE IF NOT EXISTS public.polls (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    description TEXT,
    type TEXT DEFAULT 'Poll', -- 'Election', 'Poll', 'Survey'
    ends_at TIMESTAMPTZ NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.poll_options (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    poll_id UUID REFERENCES public.polls ON DELETE CASCADE,
    label TEXT NOT NULL,
    vote_count INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS public.poll_votes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    poll_id UUID REFERENCES public.polls ON DELETE CASCADE,
    user_id UUID REFERENCES auth.users ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT now(),
    UNIQUE(poll_id, user_id)
);

-- 6. CAMPUSTALK (REAL-TIME MESSAGING)
-- Ensure participant columns exist even if the table already exists
ALTER TABLE public.conversations ADD COLUMN IF NOT EXISTS participant1_id UUID REFERENCES auth.users ON DELETE CASCADE;
ALTER TABLE public.conversations ADD COLUMN IF NOT EXISTS participant2_id UUID REFERENCES auth.users ON DELETE CASCADE;

CREATE TABLE IF NOT EXISTS public.conversations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    participant1_id UUID REFERENCES auth.users ON DELETE CASCADE,
    participant2_id UUID REFERENCES auth.users ON DELETE CASCADE,
    last_message TEXT,
    last_message_at TIMESTAMPTZ DEFAULT now(),
    created_at TIMESTAMPTZ DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id UUID REFERENCES public.conversations ON DELETE CASCADE,
    sender_id UUID REFERENCES auth.users ON DELETE CASCADE,
    content TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 7. GLOBAL PERMISSIONS (DEVELOPMENT MODE)
-- Disable RLS for all tables to ensure the Android app connects instantly
ALTER TABLE public.profiles DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.marketplace_items DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.announcements DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.events DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.security_alerts DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.polls DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.poll_options DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.poll_votes DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.conversations DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.messages DISABLE ROW LEVEL SECURITY;

-- 8. INITIAL ADMIN SETUP (Run this separately if you want to promote a user)
-- UPDATE public.profiles SET role = 'admin' WHERE student_number = 'YOUR_ID_HERE';

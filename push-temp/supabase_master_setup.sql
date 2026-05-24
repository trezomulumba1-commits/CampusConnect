-- =======================================================================================
-- CAMPUS CONNECT: MASTER DATABASE SETUP & AUTH SYNC
-- Paste this entire block into the Supabase SQL Editor and click RUN.
-- =======================================================================================

-- 1. CLEANUP & INITIALIZATION
-- This ensures we start with a clean, consistent schema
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
    role TEXT DEFAULT 'student',
    avatar_url TEXT,
    is_verified_seller BOOLEAN DEFAULT FALSE,
    verification_status TEXT DEFAULT 'none', -- 'none', 'pending', 'verified', 'rejected'
    id_card_url TEXT,
    nrc_url TEXT,
    verification_notes TEXT,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 2. AUTOMATED PROFILE TRIGGER
-- This function runs every time a new user signs up in auth.users
-- It pulls data from the metadata sent by the Android app
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS trigger AS $$
BEGIN
  INSERT INTO public.profiles (id, full_name, initials, student_number)
  VALUES (
    new.id,
    COALESCE(new.raw_user_meta_data->>'full_name', 'Campus User'),
    COALESCE(new.raw_user_meta_data->>'initials', 'CU'),
    UPPER(SUBSTRING(new.id::text FROM 1 FOR 6)) -- Default student number from ID
  )
  ON CONFLICT (id) DO NOTHING;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Bind the trigger to auth.users
DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- 3. SECURITY & PERMISSIONS (Development Mode)
-- Disable RLS for all core tables to ensure immediate connectivity
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;

-- Allow users to read all profiles (social features)
DROP POLICY IF EXISTS "Profiles are viewable by everyone" ON public.profiles;
CREATE POLICY "Profiles are viewable by everyone" ON public.profiles
  FOR SELECT USING (true);

-- Allow users to update only their own profile
DROP POLICY IF EXISTS "Users can update own profile" ON public.profiles;
CREATE POLICY "Users can update own profile" ON public.profiles
  FOR UPDATE USING (auth.uid() = id);

-- Allow system/trigger to insert profiles (handled by SECURITY DEFINER above)

-- 4. ADDITIONAL TABLES SYNC (Ensure all exist)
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

-- Disable RLS for ease of development on these tables
ALTER TABLE public.announcements DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.events DISABLE ROW LEVEL SECURITY;

-- 6. CONFIGURATION CHECKLIST
-- [ ] Go to Supabase Dashboard -> Authentication -> Settings
-- [ ] DISABLE "Confirm email" to allow instant login
-- [ ] Check that Site URL points to your app or localhost

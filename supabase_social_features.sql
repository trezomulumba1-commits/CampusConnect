-- =======================================================================================
-- CAMPUS CONNECT: ADVANCED SOCIAL FEATURES & DATA GENERATOR
-- This adds the tables for Groups (Spaces) and links everything together.
-- =======================================================================================

-- 1. ADD SPACES TABLE
CREATE TABLE IF NOT EXISTS public.groups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    description TEXT,
    member_count TEXT DEFAULT '0 Members',
    category TEXT,
    theme_color TEXT DEFAULT '#000000',
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 2. ADD SAVED POSTS TABLE
CREATE TABLE IF NOT EXISTS public.saved_posts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users ON DELETE CASCADE,
    post_id UUID,
    post_type TEXT, -- 'announcement' or 'event'
    saved_at TIMESTAMPTZ DEFAULT now()
);

-- 3. INJECT SOME INITIAL SPACES DATA
INSERT INTO public.groups (name, description, member_count, category, theme_color) VALUES
('Tech & Code', 'The official hub for engineering and IT students.', '1.2k Members', 'Academic', '#1D9BF0'),
('Drama Society', 'All things theatre and performance.', '245 Members', 'Arts', '#E91E63'),
('E-Sports Africa', 'Competitive gaming and tournament organization.', '890 Members', 'Gaming', '#9C27B0'),
('Chess Masters', 'Strategic brilliance in the student hub.', '112 Members', 'Recreation', '#4CAF50');

-- Unlock for development
ALTER TABLE public.groups DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.saved_posts DISABLE ROW LEVEL SECURITY;

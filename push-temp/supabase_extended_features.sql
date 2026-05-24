-- =======================================================================================
-- CAMPUS CONNECT: EXTENDED ECOSYSTEM INFRASTRUCTURE
-- =======================================================================================

-- 1. SECURITY & RED ALERT SYSTEM
CREATE TABLE IF NOT EXISTS public.security_alerts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users ON DELETE CASCADE,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    status TEXT DEFAULT 'Active', -- 'Active', 'Responding', 'Resolved'
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 2. VERIFIED MARKETPLACE
CREATE TABLE IF NOT EXISTS public.marketplace_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    seller_id UUID REFERENCES auth.users ON DELETE CASCADE,
    title TEXT NOT NULL,
    description TEXT,
    price DECIMAL(10,2),
    category TEXT, -- 'Tech', 'Books', 'Furniture', 'Other'
    condition TEXT, -- 'New', 'Used - Excellent', 'Used - Fair'
    image_url TEXT,
    is_sold BOOLEAN DEFAULT FALSE,
    is_approved BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 3. ELECTION HUB
CREATE TABLE IF NOT EXISTS public.polls (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    description TEXT,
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

-- 4. SMART RESOURCE MONITOR
CREATE TABLE IF NOT EXISTS public.campus_resources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    capacity INT,
    current_occupancy INT DEFAULT 0,
    type TEXT, -- 'Gym', 'Library', 'Cafeteria'
    last_updated TIMESTAMPTZ DEFAULT now()
);

-- 5. AI SENTINEL LOGS
CREATE TABLE IF NOT EXISTS public.sentinel_flags (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    item_type TEXT, -- 'Post', 'Comment', 'Profile'
    item_id UUID,
    reason TEXT,
    confidence_score FLOAT,
    status TEXT DEFAULT 'Flagged', -- 'Flagged', 'Ignored', 'Action Taken'
    created_at TIMESTAMPTZ DEFAULT now()
);

-- Unlock RLS for development
ALTER TABLE public.security_alerts DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.marketplace_items DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.polls DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.poll_options DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.campus_resources DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.sentinel_flags DISABLE ROW LEVEL SECURITY;

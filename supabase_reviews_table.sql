-- =====================================================
-- CampusConnect Landing Page Reviews Table
-- Run this in the Supabase SQL Editor
-- =====================================================

CREATE TABLE IF NOT EXISTS landing_page_reviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    role TEXT,
    content TEXT NOT NULL,
    rating INT DEFAULT 5 CHECK (rating >= 1 AND rating <= 5),
    created_at TIMESTAMPTZ DEFAULT now(),
    is_approved BOOLEAN DEFAULT true
);

ALTER TABLE landing_page_reviews ENABLE ROW LEVEL SECURITY;

-- Allow public to insert reviews (anyone can submit)
CREATE POLICY "Allow public insert" ON landing_page_reviews
    FOR INSERT WITH CHECK (true);

-- Allow public to read approved reviews
CREATE POLICY "Allow public read" ON landing_page_reviews
    FOR SELECT USING (is_approved = true);

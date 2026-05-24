-- =====================================================
-- CampusConnect Landing Page Analytics Counter
-- Run this in the Supabase SQL Editor
-- =====================================================

-- 1. Create the counter table
CREATE TABLE IF NOT EXISTS landing_page_stats (
    id INT PRIMARY KEY DEFAULT 1,
    page_views BIGINT DEFAULT 0,
    demo_clicks BIGINT DEFAULT 0,
    last_visit TIMESTAMPTZ DEFAULT now()
);

-- 2. Insert the initial row (only one row ever exists)
INSERT INTO landing_page_stats (id, page_views, demo_clicks)
VALUES (1, 0, 0)
ON CONFLICT (id) DO NOTHING;

-- 3. Create atomic increment functions (safe for concurrent visitors)
CREATE OR REPLACE FUNCTION increment_page_views()
RETURNS BIGINT AS $$
DECLARE
    new_count BIGINT;
BEGIN
    UPDATE landing_page_stats
    SET page_views = page_views + 1, last_visit = now()
    WHERE id = 1
    RETURNING page_views INTO new_count;
    RETURN new_count;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE OR REPLACE FUNCTION increment_demo_clicks()
RETURNS BIGINT AS $$
DECLARE
    new_count BIGINT;
BEGIN
    UPDATE landing_page_stats
    SET demo_clicks = demo_clicks + 1
    WHERE id = 1
    RETURNING demo_clicks INTO new_count;
    RETURN new_count;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- 4. Allow anonymous/public reads
ALTER TABLE landing_page_stats ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow public read" ON landing_page_stats
    FOR SELECT USING (true);

-- 5. Grant execute on functions to anon role
GRANT EXECUTE ON FUNCTION increment_page_views() TO anon;
GRANT EXECUTE ON FUNCTION increment_demo_clicks() TO anon;
GRANT EXECUTE ON FUNCTION increment_page_views() TO authenticated;
GRANT EXECUTE ON FUNCTION increment_demo_clicks() TO authenticated;

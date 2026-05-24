-- =======================================================================================
-- CAMPUS CONNECT: ROLE-BASED ACCESS CONTROL (RBAC)
-- Provisions the hierarchy for SOLO (God Admin) and Level 2 (Staff).
-- =======================================================================================

-- 1. ADD ROLE TO PROFILES
ALTER TABLE public.profiles 
ADD COLUMN IF NOT EXISTS role TEXT DEFAULT 'Student'; 

-- Roles: 'SOLO', 'Staff', 'Student'

-- 2. CREATE PERMISSIONS VIEW (FOR ADMIN DOCUMENTATION)
-- SOLO: All Nodes (Security, Sentinel, Elections, Market, Feed, Users, Inquiry)
-- Staff: Content Nodes (Market, Feed, Inquiry)

-- 3. INITIALIZE ADMIN ROLES
-- Assuming the user's ID or email here (using a placeholder)
-- To be executed manually or for specific users:
-- UPDATE public.profiles SET role = 'SOLO' WHERE full_name = 'Admin SOLO';

-- 4. UNLOCK FOR DEVELOPMENT
-- Ensure we can query roles in the dashboard
ALTER TABLE public.profiles DISABLE ROW LEVEL SECURITY;

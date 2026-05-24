-- =======================================================================================
-- CAMPUS CONNECT: ADMIN COMMUNICATION & INQUIRY INFRASTRUCTURE
-- Adds support for students asking questions and department-level messaging.
-- =======================================================================================

-- 1. STUDENT INQUIRIES (Questions for Admin)
CREATE TABLE IF NOT EXISTS public.inquiries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth.users ON DELETE SET NULL,
    full_name TEXT NOT NULL,
    student_id TEXT,
    category TEXT DEFAULT 'General', -- 'Academic', 'Security', 'Maintenance', 'General'
    subject TEXT NOT NULL,
    message TEXT NOT NULL,
    status TEXT DEFAULT 'Pending', -- 'Pending', 'In Progress', 'Resolved'
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 2. DEPARTMENT BROADCASTS (Restricted to verified department channels)
CREATE TABLE IF NOT EXISTS public.department_channels (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    dept_name TEXT NOT NULL,
    faculty TEXT NOT NULL,
    admin_id UUID REFERENCES auth.users ON DELETE SET NULL,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 3. INJECT SOME INITIAL INQUIRY DATA
INSERT INTO public.inquiries (full_name, student_id, category, subject, message, status) VALUES
('Marcus Holloway', 'ST-4421', 'Academic', 'Midterm Clashes', 'I have two exams scheduled at the same time in Hall B.', 'Pending'),
('Sarah Chen', 'ST-4902', 'Security', 'Lost Card', 'I lost my student ID near the cafeteria. Need a replacement.', 'In Progress'),
('Elena Volkov', 'ST-5011', 'General', 'Hackathon Registration', 'When does the early-bird sign up end?', 'Pending');

-- Unlock RLS for development
ALTER TABLE public.inquiries DISABLE ROW LEVEL SECURITY;
ALTER TABLE public.department_channels DISABLE ROW LEVEL SECURITY;

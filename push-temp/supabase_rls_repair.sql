-- =======================================================================================
-- CAMPUS CONNECT: MASTER ROW LEVEL SECURITY (RLS) REPAIR SCRIPT
-- Paste this entire block into the Supabase SQL Editor and click RUN.
-- This script configures robust, error-free RLS policies for all tables.
-- =======================================================================================

-- ---------------------------------------------------------------------------------------
-- CLEANUP: Drop all old policies to prevent conflicts
-- ---------------------------------------------------------------------------------------
DROP POLICY IF EXISTS "Public Profiles" ON public.profiles;
DROP POLICY IF EXISTS "Self Manage Profile" ON public.profiles;
DROP POLICY IF EXISTS "Profiles are viewable by everyone" ON public.profiles;
DROP POLICY IF EXISTS "Users can update own profile" ON public.profiles;
DROP POLICY IF EXISTS "Allow public select on profiles" ON public.profiles;
DROP POLICY IF EXISTS "Allow insert own profile" ON public.profiles;
DROP POLICY IF EXISTS "Allow update own profile" ON public.profiles;

DROP POLICY IF EXISTS "Chat Access" ON public.messages;
DROP POLICY IF EXISTS "Allow select messages" ON public.messages;
DROP POLICY IF EXISTS "Allow insert messages" ON public.messages;
DROP POLICY IF EXISTS "Allow update messages" ON public.messages;

DROP POLICY IF EXISTS "Market Access" ON public.marketplace_items;
DROP POLICY IF EXISTS "Allow select marketplace" ON public.marketplace_items;
DROP POLICY IF EXISTS "Allow insert marketplace" ON public.marketplace_items;
DROP POLICY IF EXISTS "Allow update marketplace" ON public.marketplace_items;
DROP POLICY IF EXISTS "Allow delete marketplace" ON public.marketplace_items;

DROP POLICY IF EXISTS "Allow select on conversations" ON public.conversations;
DROP POLICY IF EXISTS "Allow insert conversations" ON public.conversations;
DROP POLICY IF EXISTS "Allow update conversations" ON public.conversations;

DROP POLICY IF EXISTS "Allow select on participants" ON public.conversation_participants;
DROP POLICY IF EXISTS "Allow insert on participants" ON public.conversation_participants;
DROP POLICY IF EXISTS "Allow update on participants" ON public.conversation_participants;

DROP POLICY IF EXISTS "Allow select security_alerts" ON public.security_alerts;
DROP POLICY IF EXISTS "Allow insert security_alerts" ON public.security_alerts;
DROP POLICY IF EXISTS "Allow update security_alerts" ON public.security_alerts;

DROP POLICY IF EXISTS "Personal Notifications" ON public.notifications;
DROP POLICY IF EXISTS "Users can view their own notifications" ON public.notifications;
DROP POLICY IF EXISTS "System can insert notifications" ON public.notifications;
DROP POLICY IF EXISTS "Allow select notifications" ON public.notifications;
DROP POLICY IF EXISTS "Allow insert notifications" ON public.notifications;
DROP POLICY IF EXISTS "Allow update notifications" ON public.notifications;

DROP POLICY IF EXISTS "Allow select user_devices" ON public.user_devices;
DROP POLICY IF EXISTS "Allow insert user_devices" ON public.user_devices;
DROP POLICY IF EXISTS "Allow update user_devices" ON public.user_devices;

-- ---------------------------------------------------------------------------------------
-- 1. PROFILES TABLE RLS CONFIGURATION
-- ---------------------------------------------------------------------------------------
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow public select on profiles" ON public.profiles 
  FOR SELECT USING (true);

CREATE POLICY "Allow insert own profile" ON public.profiles 
  FOR INSERT WITH CHECK (auth.uid() = id);

CREATE POLICY "Allow update own profile" ON public.profiles 
  FOR UPDATE USING (auth.uid() = id);

-- ---------------------------------------------------------------------------------------
-- 2. CONVERSATIONS TABLE RLS CONFIGURATION
-- ---------------------------------------------------------------------------------------
ALTER TABLE public.conversations ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow select on conversations" ON public.conversations 
  FOR SELECT USING (
    auth.uid() = participant1_id 
    OR auth.uid() = participant2_id 
    OR EXISTS (
      SELECT 1 FROM public.conversation_participants cp 
      WHERE cp.conversation_id = id AND cp.user_id = auth.uid()
    )
  );

CREATE POLICY "Allow insert conversations" ON public.conversations 
  FOR INSERT WITH CHECK (true);

CREATE POLICY "Allow update conversations" ON public.conversations 
  FOR UPDATE USING (
    auth.uid() = participant1_id 
    OR auth.uid() = participant2_id 
    OR EXISTS (
      SELECT 1 FROM public.conversation_participants cp 
      WHERE cp.conversation_id = id AND cp.user_id = auth.uid()
    )
  );

-- ---------------------------------------------------------------------------------------
-- 3. CONVERSATION PARTICIPANTS TABLE RLS CONFIGURATION
-- ---------------------------------------------------------------------------------------
ALTER TABLE public.conversation_participants ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow select on participants" ON public.conversation_participants 
  FOR SELECT USING (true);

CREATE POLICY "Allow insert on participants" ON public.conversation_participants 
  FOR INSERT WITH CHECK (true);

CREATE POLICY "Allow update on participants" ON public.conversation_participants 
  FOR UPDATE USING (auth.uid() = user_id);

-- ---------------------------------------------------------------------------------------
-- 4. MESSAGES TABLE RLS CONFIGURATION
-- ---------------------------------------------------------------------------------------
ALTER TABLE public.messages ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow select messages" ON public.messages 
  FOR SELECT USING (
    sender_id = auth.uid() 
    OR EXISTS (
      SELECT 1 FROM public.conversations c 
      WHERE c.id = conversation_id 
      AND (c.participant1_id = auth.uid() OR c.participant2_id = auth.uid())
    )
    OR EXISTS (
      SELECT 1 FROM public.conversation_participants cp 
      WHERE cp.conversation_id = conversation_id 
      AND cp.user_id = auth.uid()
    )
  );

CREATE POLICY "Allow insert messages" ON public.messages 
  FOR INSERT WITH CHECK (sender_id = auth.uid());

CREATE POLICY "Allow update messages" ON public.messages 
  FOR UPDATE USING (sender_id = auth.uid());

-- ---------------------------------------------------------------------------------------
-- 5. MARKETPLACE ITEMS (CAMPUS TRADE) RLS CONFIGURATION
-- ---------------------------------------------------------------------------------------
ALTER TABLE public.marketplace_items ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow select marketplace" ON public.marketplace_items 
  FOR SELECT USING (is_approved = true OR auth.uid() = seller_id);

CREATE POLICY "Allow insert marketplace" ON public.marketplace_items 
  FOR INSERT WITH CHECK (auth.uid() = seller_id);

CREATE POLICY "Allow update marketplace" ON public.marketplace_items 
  FOR UPDATE USING (auth.uid() = seller_id);

CREATE POLICY "Allow delete marketplace" ON public.marketplace_items 
  FOR DELETE USING (auth.uid() = seller_id);

-- ---------------------------------------------------------------------------------------
-- 6. SECURITY ALERTS TABLE RLS CONFIGURATION
-- ---------------------------------------------------------------------------------------
ALTER TABLE public.security_alerts ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow select security_alerts" ON public.security_alerts 
  FOR SELECT USING (
    auth.uid() = user_id 
    OR EXISTS (
      SELECT 1 FROM public.profiles p 
      WHERE p.id = auth.uid() AND p.role = 'admin'
    )
  );

CREATE POLICY "Allow insert security_alerts" ON public.security_alerts 
  FOR INSERT WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Allow update security_alerts" ON public.security_alerts 
  FOR UPDATE USING (
    auth.uid() = user_id 
    OR EXISTS (
      SELECT 1 FROM public.profiles p 
      WHERE p.id = auth.uid() AND p.role = 'admin'
    )
  );

-- ---------------------------------------------------------------------------------------
-- 7. NOTIFICATIONS TABLE RLS CONFIGURATION
-- ---------------------------------------------------------------------------------------
ALTER TABLE public.notifications ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow select notifications" ON public.notifications 
  FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Allow insert notifications" ON public.notifications 
  FOR INSERT WITH CHECK (true);

CREATE POLICY "Allow update notifications" ON public.notifications 
  FOR UPDATE USING (auth.uid() = user_id);

-- ---------------------------------------------------------------------------------------
-- 8. USER DEVICES TABLE RLS CONFIGURATION
-- ---------------------------------------------------------------------------------------
ALTER TABLE public.user_devices ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow select user_devices" ON public.user_devices 
  FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Allow insert user_devices" ON public.user_devices 
  FOR INSERT WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Allow update user_devices" ON public.user_devices 
  FOR UPDATE USING (auth.uid() = user_id);

-- ---------------------------------------------------------------------------------------
-- FORCE REFRESH: Refresh PostgREST schema cache
-- ---------------------------------------------------------------------------------------
NOTIFY pgrst, 'reload schema';

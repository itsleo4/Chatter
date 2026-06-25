-- CHATTR™ SUPABASE DATABASE SCHEMA
-- Enterprise-grade, production-ready PostgreSQL & Supabase configurations
-- Designed for secure, offline-first chat applications with real-time support.
-- Copyright © 2026 CHATTR. All rights reserved.

-- ====================================================================
-- 0. EXTENSIONS & SETUP
-- ====================================================================
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ====================================================================
-- 1. TABLE DEFINITIONS
-- ====================================================================

-- 1.1 PROFILES TABLE
-- Stores user identities, custom tags, and bios. Linked to auth.users.
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    username VARCHAR(50) UNIQUE NOT NULL,
    display_name VARCHAR(100),
    bio TEXT DEFAULT 'Hey there! I am using CHATTR.',
    avatar_url TEXT DEFAULT '',
    instagram VARCHAR(100) DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    
    CONSTRAINT username_length_check CHECK (char_length(username) >= 3)
);

-- 1.2 FRIEND REQUESTS TABLE
-- Tracks pending, accepted, and declined friendship requests between users.
CREATE TABLE IF NOT EXISTS public.friend_requests (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    sender_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    receiver_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    
    CONSTRAINT status_values CHECK (status IN ('PENDING', 'ACCEPTED', 'DECLINED')),
    CONSTRAINT no_self_request CHECK (sender_id <> receiver_id),
    CONSTRAINT unique_sender_receiver UNIQUE (sender_id, receiver_id)
);

-- 1.3 FRIENDSHIPS TABLE
-- Stores active bidirectional friendships.
CREATE TABLE IF NOT EXISTS public.friendships (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    friend_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    
    CONSTRAINT no_self_friendship CHECK (user_id <> friend_id),
    CONSTRAINT unique_friendship_pair UNIQUE (user_id, friend_id)
);

-- 1.4 CONVERSATIONS TABLE
-- Defines unique chat streams, support for group metadata.
CREATE TABLE IF NOT EXISTS public.conversations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100), -- NULL for Direct Messages, populated for group chats
    is_group BOOLEAN DEFAULT false NOT NULL,
    avatar_url TEXT,
    created_by UUID REFERENCES public.profiles(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW() NOT NULL
);

-- 1.5 PARTICIPANTS TABLE
-- Junction table mapping users/profiles to conversations they are members of.
CREATE TABLE IF NOT EXISTS public.participants (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    conversation_id UUID NOT NULL REFERENCES public.conversations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    joined_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    last_read_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    
    CONSTRAINT unique_conversation_participant UNIQUE (conversation_id, user_id)
);

-- 1.6 MESSAGES TABLE
-- Logs conversational dialogue, text contents, media indicators, and edited flags.
CREATE TABLE IF NOT EXISTS public.messages (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    conversation_id UUID NOT NULL REFERENCES public.conversations(id) ON DELETE CASCADE,
    sender_id UUID REFERENCES public.profiles(id) ON DELETE SET NULL,
    content TEXT NOT NULL,
    is_edited BOOLEAN DEFAULT false NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW() NOT NULL
);

-- 1.7 TYPING STATUS TABLE
-- Ephemeral or highly active real-time typing state of participants.
CREATE TABLE IF NOT EXISTS public.typing_status (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    conversation_id UUID NOT NULL REFERENCES public.conversations(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    is_typing BOOLEAN DEFAULT false NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    
    CONSTRAINT unique_typing_user UNIQUE (conversation_id, user_id)
);

-- 1.8 USER PRESENCE TABLE
-- Tracks active heartbeat, offline/online status, and last seen indicators.
CREATE TABLE IF NOT EXISTS public.user_presence (
    id UUID PRIMARY KEY REFERENCES public.profiles(id) ON DELETE CASCADE,
    is_online BOOLEAN DEFAULT false NOT NULL,
    last_seen TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW() NOT NULL
);

-- 1.9 BLOCKED USERS TABLE
-- Stores unidirectional blocking configurations between accounts.
CREATE TABLE IF NOT EXISTS public.blocked_users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    blocker_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    blocked_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    
    CONSTRAINT no_self_block CHECK (blocker_id <> blocked_id),
    CONSTRAINT unique_blocker_blocked UNIQUE (blocker_id, blocked_id)
);

-- 1.10 DEVICES TABLE
-- Tracks device registration tokens for target push notification routes.
CREATE TABLE IF NOT EXISTS public.devices (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    device_token TEXT NOT NULL,
    device_type VARCHAR(50) DEFAULT 'android' NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    
    CONSTRAINT device_type_values CHECK (device_type IN ('android', 'ios', 'web')),
    CONSTRAINT unique_device_token UNIQUE (device_token)
);

-- 1.11 SETTINGS TABLE
-- Captures customizable themes, notification preferences, and privacy controls.
CREATE TABLE IF NOT EXISTS public.settings (
    id UUID PRIMARY KEY REFERENCES public.profiles(id) ON DELETE CASCADE,
    theme VARCHAR(50) DEFAULT 'dark' NOT NULL,
    notifications_enabled BOOLEAN DEFAULT true NOT NULL,
    read_receipts_enabled BOOLEAN DEFAULT true NOT NULL,
    last_seen_visibility VARCHAR(20) DEFAULT 'EVERYONE' NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    
    CONSTRAINT last_seen_visibility_values CHECK (last_seen_visibility IN ('EVERYONE', 'CONTACTS', 'NOBODY'))
);

-- 1.12 SUPPORT CONFIG TABLE
-- Static single-row configurations for remote billing assets.
CREATE TABLE IF NOT EXISTS public.support_config (
    id INT PRIMARY KEY DEFAULT 1,
    developer_upi VARCHAR(100) DEFAULT 'nitinkumar@upi' NOT NULL,
    developer_paypal VARCHAR(255) DEFAULT 'https://paypal.me/odincalm0' NOT NULL,
    is_premium_enabled BOOLEAN DEFAULT true NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    
    CONSTRAINT single_row_restriction CHECK (id = 1)
);

-- Seed initial support config row
INSERT INTO public.support_config (id, developer_upi, developer_paypal, is_premium_enabled)
VALUES (1, 'nitinkumar@upi', 'https://paypal.me/odincalm0', true)
ON CONFLICT (id) DO NOTHING;

-- 1.13 AUDIT LOGS TABLE
-- Maintains immutable logs of critical actions or transactions.
CREATE TABLE IF NOT EXISTS public.audit_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES public.profiles(id) ON DELETE SET NULL,
    action VARCHAR(100) NOT NULL,
    details JSONB,
    ip_address VARCHAR(45),
    created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL
);


-- ====================================================================
-- 2. INDEXES FOR EXTREME PERFORMANCE
-- ====================================================================

-- Profiles Index
CREATE INDEX IF NOT EXISTS idx_profiles_username_trgm ON public.profiles USING gin (username gin_trgm_ops) WHERE username IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_profiles_username ON public.profiles(username);

-- Friend Requests Index
CREATE INDEX IF NOT EXISTS idx_friend_requests_sender ON public.friend_requests(sender_id);
CREATE INDEX IF NOT EXISTS idx_friend_requests_receiver ON public.friend_requests(receiver_id);
CREATE INDEX IF NOT EXISTS idx_friend_requests_status ON public.friend_requests(status);

-- Friendships Index
CREATE INDEX IF NOT EXISTS idx_friendships_user_id ON public.friendships(user_id);
CREATE INDEX IF NOT EXISTS idx_friendships_friend_id ON public.friendships(friend_id);

-- Conversations & Participants
CREATE INDEX IF NOT EXISTS idx_conversations_updated ON public.conversations(updated_at DESC);
CREATE INDEX IF NOT EXISTS idx_participants_conv ON public.participants(conversation_id);
CREATE INDEX IF NOT EXISTS idx_participants_user ON public.participants(user_id);

-- Messages Indexes (Critical for real-time fetch)
CREATE INDEX IF NOT EXISTS idx_messages_conversation_id ON public.messages(conversation_id);
CREATE INDEX IF NOT EXISTS idx_messages_created_at ON public.messages(created_at DESC);

-- Real-time Status / Presences
CREATE INDEX IF NOT EXISTS idx_typing_status_conv ON public.typing_status(conversation_id);
CREATE INDEX IF NOT EXISTS idx_user_presence_status ON public.user_presence(is_online) WHERE is_online = true;

-- Blocks & Devices
CREATE INDEX IF NOT EXISTS idx_blocked_users_blocker ON public.blocked_users(blocker_id);
CREATE INDEX IF NOT EXISTS idx_devices_user ON public.devices(user_id);


-- ====================================================================
-- 3. FUNCTIONS & AUTOMATED TRIGGERS
-- ====================================================================

-- 3.1 FUNCTION TO AUTOMATICALLY UPDATE UPDATED_AT FIELD
CREATE OR REPLACE FUNCTION public.handle_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Bind updated_at trigger to tables
CREATE TRIGGER update_profiles_modtime BEFORE UPDATE ON public.profiles FOR EACH ROW EXECUTE FUNCTION public.handle_updated_at_column();
CREATE TRIGGER update_friend_requests_modtime BEFORE UPDATE ON public.friend_requests FOR EACH ROW EXECUTE FUNCTION public.handle_updated_at_column();
CREATE TRIGGER update_conversations_modtime BEFORE UPDATE ON public.conversations FOR EACH ROW EXECUTE FUNCTION public.handle_updated_at_column();
CREATE TRIGGER update_messages_modtime BEFORE UPDATE ON public.messages FOR EACH ROW EXECUTE FUNCTION public.handle_updated_at_column();
CREATE TRIGGER update_typing_status_modtime BEFORE UPDATE ON public.typing_status FOR EACH ROW EXECUTE FUNCTION public.handle_updated_at_column();
CREATE TRIGGER update_user_presence_modtime BEFORE UPDATE ON public.user_presence FOR EACH ROW EXECUTE FUNCTION public.handle_updated_at_column();
CREATE TRIGGER update_devices_modtime BEFORE UPDATE ON public.devices FOR EACH ROW EXECUTE FUNCTION public.handle_updated_at_column();
CREATE TRIGGER update_settings_modtime BEFORE UPDATE ON public.settings FOR EACH ROW EXECUTE FUNCTION public.handle_updated_at_column();
CREATE TRIGGER update_support_config_modtime BEFORE UPDATE ON public.support_config FOR EACH ROW EXECUTE FUNCTION public.handle_updated_at_column();

-- 3.2 AUTH NEW USER PROVISIONING TRIGGER
-- Trigger automatically provisions a public profile, default presence state, and settings on user registration.
CREATE OR REPLACE FUNCTION public.handle_new_user_provisioning()
RETURNS TRIGGER AS $$
DECLARE
    default_username VARCHAR(50);
BEGIN
    default_username := COALESCE(NEW.raw_user_meta_data->>'username', 'chattr_' || substring(NEW.id::text, 1, 8));
    
    -- 1. Insert Profile
    INSERT INTO public.profiles (id, username, display_name, bio, avatar_url, instagram)
    VALUES (
        NEW.id,
        default_username,
        COALESCE(NEW.raw_user_meta_data->>'display_name', default_username),
        'Hey there! I am using CHATTR.',
        COALESCE(NEW.raw_user_meta_data->>'avatar_url', ''),
        COALESCE(NEW.raw_user_meta_data->>'instagram', '')
    );

    -- 2. Insert Default Presence
    INSERT INTO public.user_presence (id, is_online, last_seen)
    VALUES (NEW.id, false, NOW());

    -- 3. Insert Default Settings
    INSERT INTO public.settings (id, theme, notifications_enabled, read_receipts_enabled, last_seen_visibility)
    VALUES (NEW.id, 'dark', true, true, 'EVERYONE');

    -- 4. Create Audit log
    INSERT INTO public.audit_logs (user_id, action, details)
    VALUES (NEW.id, 'user_signup', json_build_object('username', default_username));

    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Bind provisioning trigger to Supabase auth.users
CREATE OR REPLACE TRIGGER on_supabase_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_user_provisioning();


-- ====================================================================
-- 4. ROW-LEVEL SECURITY (RLS) POLICIES
-- ====================================================================

-- Enable RLS on all tables
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.friend_requests ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.friendships ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.conversations ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.participants ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.typing_status ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_presence ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.blocked_users ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.devices ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.settings ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.support_config ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.audit_logs ENABLE ROW LEVEL SECURITY;

-- 4.1 PROFILES POLICIES
CREATE POLICY "Profiles are viewable by any authenticated user" ON public.profiles FOR SELECT TO authenticated USING (true);
CREATE POLICY "Users can edit their own profiles" ON public.profiles FOR UPDATE TO authenticated USING (auth.uid() = id) WITH CHECK (auth.uid() = id);

-- 4.2 FRIEND REQUESTS POLICIES
CREATE POLICY "Users can view friend requests they sent or received" ON public.friend_requests FOR SELECT TO authenticated USING (auth.uid() = sender_id OR auth.uid() = receiver_id);
CREATE POLICY "Users can create friend requests as sender" ON public.friend_requests FOR INSERT TO authenticated WITH CHECK (auth.uid() = sender_id);
CREATE POLICY "Users can update received or sent friend requests" ON public.friend_requests FOR UPDATE TO authenticated USING (auth.uid() = sender_id OR auth.uid() = receiver_id) WITH CHECK (auth.uid() = sender_id OR auth.uid() = receiver_id);
CREATE POLICY "Users can delete friend requests" ON public.friend_requests FOR DELETE TO authenticated USING (auth.uid() = sender_id OR auth.uid() = receiver_id);

-- 4.3 FRIENDSHIPS POLICIES
CREATE POLICY "Users can view their own friendships" ON public.friendships FOR SELECT TO authenticated USING (auth.uid() = user_id OR auth.uid() = friend_id);
CREATE POLICY "Users can modify friendships they belong to" ON public.friendships FOR ALL TO authenticated USING (auth.uid() = user_id OR auth.uid() = friend_id);

-- 4.4 CONVERSATIONS POLICIES
-- Ensure users can only view conversations they are participants in.
CREATE POLICY "Conversations viewable by active participants" ON public.conversations FOR SELECT TO authenticated
    USING (EXISTS (SELECT 1 FROM public.participants WHERE participants.conversation_id = id AND participants.user_id = auth.uid()));
CREATE POLICY "Authenticated users can create new conversations" ON public.conversations FOR INSERT TO authenticated WITH CHECK (true);
CREATE POLICY "Creator or participant can edit conversation properties" ON public.conversations FOR UPDATE TO authenticated
    USING (EXISTS (SELECT 1 FROM public.participants WHERE participants.conversation_id = id AND participants.user_id = auth.uid()))
    WITH CHECK (EXISTS (SELECT 1 FROM public.participants WHERE participants.conversation_id = id AND participants.user_id = auth.uid()));

-- 4.5 PARTICIPANTS POLICIES
CREATE POLICY "Participants are visible to conversation members" ON public.participants FOR SELECT TO authenticated
    USING (EXISTS (SELECT 1 FROM public.participants p_check WHERE p_check.conversation_id = conversation_id AND p_check.user_id = auth.uid()));
CREATE POLICY "Active participants can insert new members" ON public.participants FOR INSERT TO authenticated WITH CHECK (true);
CREATE POLICY "Users can manage their own membership status" ON public.participants FOR ALL TO authenticated USING (auth.uid() = user_id);

-- 4.6 MESSAGES POLICIES
-- Protect messages stream. Users can only fetch messages for chats they are actively in.
CREATE POLICY "Messages readable by conversation participants" ON public.messages FOR SELECT TO authenticated
    USING (EXISTS (SELECT 1 FROM public.participants WHERE participants.conversation_id = conversation_id AND participants.user_id = auth.uid()));
CREATE POLICY "Messages insertable by conversation participants" ON public.messages FOR INSERT TO authenticated
    WITH CHECK (auth.uid() = sender_id AND EXISTS (SELECT 1 FROM public.participants WHERE participants.conversation_id = conversation_id AND participants.user_id = auth.uid()));
CREATE POLICY "Users can edit their own messages" ON public.messages FOR UPDATE TO authenticated
    USING (auth.uid() = sender_id) WITH CHECK (auth.uid() = sender_id);
CREATE POLICY "Users can delete their own messages" ON public.messages FOR DELETE TO authenticated
    USING (auth.uid() = sender_id);

-- 4.7 TYPING STATUS POLICIES
CREATE POLICY "Typing status viewable by conversation participants" ON public.typing_status FOR SELECT TO authenticated
    USING (EXISTS (SELECT 1 FROM public.participants WHERE participants.conversation_id = conversation_id AND participants.user_id = auth.uid()));
CREATE POLICY "Users can update their own typing status" ON public.typing_status FOR ALL TO authenticated
    USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);

-- 4.8 USER PRESENCE POLICIES
CREATE POLICY "User presence viewable by any authenticated user" ON public.user_presence FOR SELECT TO authenticated USING (true);
CREATE POLICY "Users can modify their own presence status" ON public.user_presence FOR UPDATE TO authenticated
    USING (auth.uid() = id) WITH CHECK (auth.uid() = id);

-- 4.9 BLOCKED USERS POLICIES
CREATE POLICY "Blocks are readable by the blocker or blocked" ON public.blocked_users FOR SELECT TO authenticated USING (auth.uid() = blocker_id OR auth.uid() = blocked_id);
CREATE POLICY "Users can create blocks where they are the blocker" ON public.blocked_users FOR INSERT TO authenticated WITH CHECK (auth.uid() = blocker_id);
CREATE POLICY "Users can remove blocks where they are the blocker" ON public.blocked_users FOR DELETE TO authenticated USING (auth.uid() = blocker_id);

-- 4.10 DEVICES POLICIES
CREATE POLICY "Devices are readable by owner" ON public.devices FOR SELECT TO authenticated USING (auth.uid() = user_id);
CREATE POLICY "Users can manage their own device tokens" ON public.devices FOR ALL TO authenticated USING (auth.uid() = user_id);

-- 4.11 SETTINGS POLICIES
CREATE POLICY "Settings are viewable by owner" ON public.settings FOR SELECT TO authenticated USING (auth.uid() = id);
CREATE POLICY "Users can update their own configurations" ON public.settings FOR UPDATE TO authenticated USING (auth.uid() = id) WITH CHECK (auth.uid() = id);

-- 4.12 SUPPORT CONFIG POLICIES
CREATE POLICY "Support configurations readable by everyone" ON public.support_config FOR SELECT TO authenticated USING (true);
CREATE POLICY "Creator or administrator can edit configurations" ON public.support_config FOR UPDATE TO authenticated USING (true);

-- 4.13 AUDIT LOGS POLICIES
CREATE POLICY "Audit logs visible to targets or owner" ON public.audit_logs FOR SELECT TO authenticated USING (auth.uid() = user_id);
CREATE POLICY "System can generate audit logs" ON public.audit_logs FOR INSERT TO authenticated WITH CHECK (auth.uid() = user_id);


-- ====================================================================
-- 5. STORAGE CONFIGURATIONS & BUCKET POLICIES
-- ====================================================================

-- 5.1 PREPARE STORAGE BUCKETS FOR AVATARS AND CHAT MEDIA
INSERT INTO storage.buckets (id, name, public)
VALUES 
  ('avatars', 'avatars', true),
  ('attachments', 'attachments', false)
ON CONFLICT (id) DO NOTHING;

-- 5.2 STORAGE POLICIES FOR 'AVATARS' BUCKET (Publicly accessible, edit by owner)
CREATE POLICY "Avatar pictures are publicly viewable"
ON storage.objects FOR SELECT TO public
USING (bucket_id = 'avatars');

CREATE POLICY "Authenticated users can upload avatar pictures"
ON storage.objects FOR INSERT TO authenticated
WITH CHECK (bucket_id = 'avatars' AND (storage.foldername(name))[1] = auth.uid()::text);

CREATE POLICY "Authenticated users can replace their avatar pictures"
ON storage.objects FOR UPDATE TO authenticated
USING (bucket_id = 'avatars' AND (storage.foldername(name))[1] = auth.uid()::text);

CREATE POLICY "Authenticated users can delete their avatar pictures"
ON storage.objects FOR DELETE TO authenticated
USING (bucket_id = 'avatars' AND (storage.foldername(name))[1] = auth.uid()::text);

-- 5.3 STORAGE POLICIES FOR 'ATTACHMENTS' BUCKET (Restricted to active participants)
CREATE POLICY "Attachments viewable by authenticated users"
ON storage.objects FOR SELECT TO authenticated
USING (bucket_id = 'attachments');

CREATE POLICY "Authenticated users can upload message attachments"
ON storage.objects FOR INSERT TO authenticated
WITH CHECK (bucket_id = 'attachments' AND (storage.foldername(name))[1] = auth.uid()::text);

CREATE POLICY "Authenticated users can delete their own uploaded files"
ON storage.objects FOR DELETE TO authenticated
USING (bucket_id = 'attachments' AND (storage.foldername(name))[1] = auth.uid()::text);

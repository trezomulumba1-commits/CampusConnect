# CampusConnect: Centralized Campus Operations Platform 🎓

<div align="center">
  <img src="logo.png" alt="CampusConnect Logo" width="120" />
</div>

<br />

**CampusConnect** is an enterprise-grade campus management and student engagement platform designed to replace fragmented university communication tools (like unverified WhatsApp groups, scattered emails, and disconnected portals) with a single, highly secure, institution-managed ecosystem.

This repository contains the complete source code for the entire CampusConnect platform, including the **Native Android Application** and the **React-based Web Admin Dashboard**.

---

## 🚀 The Value Proposition for Institutions

Universities face critical operational challenges:
1. **Unsafe Marketplaces:** Students trade goods on public messaging apps, leading to scams and safety incidents.
2. **Fragmented Communication:** Urgent announcements get lost in spam folders.
3. **Security Delays:** Traditional campus security relies on phone calls, delaying response times.
4. **Lack of Identity Verification:** It is nearly impossible to tell if participants in "student groups" are actually registered students.

**CampusConnect solves this.**

---

## 🏗️ Platform Architecture

CampusConnect is built on a modern, highly scalable technology stack.

- **Mobile Application:** 100% Native Android built with Kotlin and Jetpack Compose. Designed with a stunning, ultra-modern "Brutal-Premium" (Vantablack) aesthetic.
- **Admin Dashboard:** A responsive web application built with React, Vite, and TailwindCSS for university administration and moderation.
- **Backend Infrastructure:** Powered by **Supabase** (PostgreSQL). Utilizes strict **Row Level Security (RLS)** to guarantee data isolation and privacy.
- **Real-Time Data:** Leveraging Supabase Realtime for instant chat, live announcements, and immediate security SOS broadcasting.

---

## 🔑 Core Modules

### 1. Enterprise Identity & Verification
Access to the network is strictly controlled. Students must register using their official university `.edu` email address or undergo manual verification (uploading their Student ID and NRC/National ID) through the Admin Dashboard before gaining full access.

### 2. Campus Trade (Verified Marketplace)
A secure peer-to-peer marketplace.
- **For Students:** Buy and sell textbooks, electronics, and furniture safely, knowing every seller is a verified student.
- **For Admins:** Every listing requires (or can be configured to require) Admin approval via the web dashboard before going live.

### 3. Sentinel Security (SOS System)
A built-in emergency response feature.
- Students can trigger a "Red Alert" which instantly broadcasts their exact GPS coordinates to campus security via the Admin Dashboard.
- Status tracking (Active -> Responding -> Resolved) ensures complete transparency.

### 4. Global Announcements & Events
- **Broadcasts:** Administrators can send global push notifications directly to the student body, ensuring critical updates are unavoidable.
- **Events Hub:** A centralized calendar for verified campus events, club meetings, and academic deadlines.

---

## 🛠️ Technical Setup & Deployment

### Prerequisites
- **Android Studio** (Koala or newer) for compiling the mobile app.
- **Node.js** (v18+) for running the Admin Dashboard.
- **Supabase Account** for backend infrastructure.

### 1. Database Configuration
1. Create a new Supabase project.
2. Navigate to the SQL Editor and execute the `TOTAL_DATABASE_SYNC.sql` file located in the root of this repository to automatically generate the schemas, triggers, and storage buckets.
3. Ensure the `campustrade` storage bucket is set to **Public**.

### 2. Mobile App (Android)
1. Open the project in Android Studio.
2. Navigate to `app/src/main/java/com/campus/connect/utils/SupabaseClient.kt`.
3. Replace the `SUPABASE_URL` and `SUPABASE_KEY` with your project's credentials.
4. Run `./gradlew assembleDebug` to build the APK.

### 3. Admin Dashboard (Web)
1. Navigate to `cd campus-connect-admin/`
2. Run `npm install` to install dependencies.
3. Rename `.env.example` to `.env` and insert your Supabase URL and Anon Key.
4. Run `npm run dev` to launch the local server, or `npm run build` to compile for Vercel/Netlify deployment.

---

## 🎨 UI/UX Design System
The platform utilizes a highly bespoke design system characterized by:
- **Vantablack Theme:** Deep, pure black backgrounds (`#000000`) for maximum OLED power efficiency and premium feel.
- **Signature Accents:** Strategic use of "Sage Green" and "Cavendish Blue" for primary actions and categorization.
- **Micro-Interactions:** Custom gesture handling and fluid Compose transition animations.

---

## 📄 License & Contact
This platform is proprietary software designed for institutional deployment. For licensing, white-labeling, or demo inquiries, please consult the repository owner.

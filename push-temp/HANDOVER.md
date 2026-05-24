# CampusConnect: Project Handoff & Technical Briefing
**Project State:** V18.5 (Integrated Ecosystem / Admin Live)
**Identity:** Student-Centric Campus Network (Non-Minimalist, High Contrast, Brand-Heavy)

## 1. Project Overview
CampusConnect is now a dual-platform ecosystem:
1. **Mobile App (Kotlin/Compose)**: Student-facing identity corridor for feeds, safety, and trade.
2. **Admin Dashboard (Next.js/TS)**: Institutional "Command Center" for moderation, security, and global broadcasts.

---

## 2. Recent Technical Achievements (V18 Mega-Update)
- **Red Alert Protocol (SOS)**: 
  - **App**: Integrated emergency SOS pings with GPS tracking.
  - **Admin**: "Security Node" created for real-time dispatch and coordinate tracking.
- **Verified Marketplace**:
  - **App**: "Market" corridor for student trade (Tech, Books, Furniture).
  - **Admin**: "Market Scrub" module for listing approval and fraud monitoring.
- **Student Election Hub**:
  - **App**: Integrated polling/voting interface for secure student choices.
  - **Admin**: "Election Controller" to initialize and manage campus-wide polls.
- **AI Sentinel Moderation**:
  - **Admin**: Established an autonomous "Sentinel Node" that flags toxic content using confidence-based AI logs.
- **Direct Backend Sync**: All 8 high-priority modules are wired directly to shared Supabase tables (`security_alerts`, `marketplace_items`, `inquiries`, etc.).

---

## 3. Architecture & Tech Stack
- **Mobile**: Kotlin + Jetpack Compose + Supabase.
- **Web (Admin)**: Next.js 15 + Tailwind + Lucide Icons + Supabase JS.
- **Database**: PostgreSQL with PostGIS support (planned) for student location tracking.

---

## 4. Feature Map: App vs Admin
| Feature | Mobile App (Student) | Admin Dashboard (Staff) |
| :--- | :--- | :--- |
| **Security** | Red SOS Trigger + Live GPS | Real-time Dispatch Map + Alert Logs |
| **Market** | Post Ad + Browse Corridor | Listing Moderation + Item Scrubbing |
| **Support** | Ask Questions / Help Desk | "Help Desk Ops" Inquiry Response |
| **Announce** | Real-time Global Feed | Global Broadcast Node (Composed in Web) |
| **Elections** | Secure Ballot Submission | Live (Anon) Tallying + Poll Mgmt |
| **Moderation** | Report Posts | AI Sentinel Logs + Content Deletion |

---

## 5. Instructions for the Next AI
- **Real-Time Continuity**: The Admin Dashboard at `http://localhost:3000` must remain in sync with the mobile build.
- **Location Security**: Ensure GPS coordinates from the `security_alerts` table are only accessible via the Admin Dashboard's secure session.
- **Branding**: Maintain the "Brutal-Premium" look across both platforms. The web app should feel like a "Mission Control" version of the mobile app.

**Handover Status:** Ecosystem stable. Admin dev server verified. Database provisioned.

# CampusConnect: Application Specification & Ground Truth

This document serves as the definitive guide for the **CampusConnect** Android application. All future modifications, features, and UI updates must adhere to the principles and configurations outlined here to maintain project integrity.

---

## 1. Core Architecture & Tech Stack
- **Language**: Kotlin 1.9+
- **UI Framework**: Jetpack Compose (Material 3)
- **Backend**: Supabase (Auth, Database, Edge Functions)
- **Design Pattern**: Single Activity (`MainActivity`) with a structured `Screen` sealed class and `AnimatedContent` for screen transitions.
- **Edge-to-Edge**: Mandatory use of `enableEdgeToEdge()` in all Activities.
- **Official Trailer**: A cinematic HTML5 animation (`campus_connect_trailer.html`) featuring the signature "Little Hands" logo pull and feature showcase.

---

## 2. Visual Identity & Branding
### Color Palette
- **SageGreen**: `#84A98C` (Primary brand color, used for status indicators, active tabs, and accents).
- **PureBlack**: `#000000` (Used for text and primary surfaces in Light mode).
- **PureWhite**: `#FFFFFF` (Used for backgrounds in Light mode).
- **SystemDark**: `#141416` (Primary background for Dark mode).

### Typography (The "Elegant" Standard)
- **Branding**: The "campus..." prefix uses a standardized `AnnotatedString`:
    - **"campus"**: `FontWeight.Black`, `FontFamily.Default`, `32.sp`.
    - **Secondary Word**: Variable fonts (e.g., `connect` in Serif, `trade` in Lobster Cursive).
- **Headings**: Standardized to `32.sp` across all main screens for perfect horizontal alignment during navigation.
- **Status Subtext**: Use monospace-style spacing (e.g., `letterSpacing = 4.sp`) for tags like `NETWORK_STABLE`.

---

## 3. Navigation System (The Unified Navigator)
### `FloatingLogoNav` Component
- **Logo Mode**: A floating circular logo (`logo_login` asset) that acts as a wheel.
    - **Motion Design**: 360-degree spring-based rotation and scale bounce on tap.
    - **Transition**: Expands into a pill-shaped menu.
- **Direct Mode**: A fixed bottom pill menu showing all 5 primary icons.
    - **Layout Clearance**: When "Direct" is active, main content must apply `padding(bottom = 80.dp)` to prevent overlap.
- **Navigation History**: A back-stack of up to 10 indices is maintained to allow "Swipe Back" navigation between tabs without resetting the app state.
- **Indices & Naming**:
    - `0`: Home (CampusConnect)
    - `1`: Spaces (CampusSpaces)
    - `2`: Trade (CampusTrade)
    - `3`: Talk (CampusTalk)
    - `4`: Identity (CampusIdentity)

---

## 4. Key Screen Specifications

### `CampusTradeScreen` (Campus Trade)
- **Posting Logic**: 
  - Exclusive to users with `is_verified_seller = true`.
  - All new posts are created with `is_approved = false` by default.
- **Multi-Image Support**: Supports up to 5 images per post, stored in `campustrade_images`.
- **Professional Attributes**: Collects Brand, Model, Condition (with Faults description), and direct Contact (Call/WhatsApp).
- **Moderation**: All student-posted items must be approved by an administrator before becoming visible to the general campus community.
- **Data Source**: Fetches approved items from `campustrade_items` table.
- **Display**: High-contrast grid with item pricing, condition, and status badges.
- **Detail View**: Full-screen detail view with image gallery, specifications, and actionable contact buttons.

### `HomeScreen`
- **Supabase Integration**: Live fetching of `announcements` and `events` tables.
- **Ghost Preview**: Long-pressing a post triggers a full-screen "Ghost View" in **inverted colors** (Dark mode -> Light preview, and vice versa).
- **Calendar Export**: Events feature an "Add to Calendar" button that triggers a system `Intent` (CalendarContract).
- **Share Logic**: Posts feature a "Share" button that triggers a system `Intent` for text/image sharing across external applications.
- **Engagement Row**: Removed "Like" and "Comment" buttons in favor of a cleaner, information-first layout.
- **Image Expansion**: Long-pressing a post image expands it to a full-screen viewer.
- **Notification Access**: A bell icon in the header provides access to the `NotificationScreen`.


### `ProfileScreen` (CampusIdentity)
- **Identity Protocol**: Users can toggle between **"Official ID"** (Initials + ID) and **"Alias"** (Username).
- **Interactive Editing**: Tapping the name or alias opens an `IdentityUpdateDialog` for real-time renaming.
- **Tab Priority**: **SAVED** (Identity Calendar) is the primary tab, **POSTS** is the secondary tab.
- **Safety**: The SOS (Red Alert) trigger is located in the Profile header as a discreet red shield icon.
- **Tools**: Settings for Interface (Logo/Direct) and Appearance (Light/Dark/System).


### `AuthScreen`
- **Elimination of "Save Info"**: The dedicated "Save Info" confirmation page has been removed for a faster onboarding flow.
- **Direct Entry**: Users proceed directly to the main app after successful identification.
- **Google Auth Integration**: Native Google Sign-In via Supabase `ComposeAuth` and Android Credential Manager.

---

## 6. Interactive Showcase Mockup Platform (`campus-connect-landing`)
- **Purpose**: Web-based presentation of the application that allows prospective users, administrators, and partners to experience the look and feel of the live app in a simulated mobile device frame.
- **Visual Design**: Sleek glassmorphism gradients, titanium hardware button bezels, and custom dark/light theme options matching the brand palette.
- **Components & Interactivity**:
  - **Sensory Synthesis**: A custom Web Audio API node generator simulating micro-interactions, success chimes, alert tones, and device vibrations.
  - **Dynamic Feed Posts**: Allows simulated creation of announcements and events, dynamically prepending new elements onto the interactive phone feeds.
  - **Closed Discussion Nodes**: Interactive space node channels with message posting capability.
  - **Verified Marketplace**: Simulated item creation adding listings immediately into the market feed. Tapping product items slides up specification detail sheets with instant chat routing.
  - **Contact Simulators**: Simulates messaging conversations with intelligent contact auto-replies.
  - **Security SOS Sentinel**: Features emergency red alert overlay with a standard 3-second countdown and a simulated sweeping alarm siren.
  - **Onboarding Bypass**: Includes a simulation login/bypass flow representing student credentials login checks.

---

## 5. Development Principles (DO NOT TEMPER)
1. **Themed Ghosting**: Any "Preview" or "Ghost" overlay MUST use the negative of the current system theme for high visual impact.
2. **Back-Stack Integrity**: Always update `navigationHistory` on tab changes to ensure "Back" behavior works like a native app.
3. **Branding Unification**: Use the "Campus..." prefix for all internal modules (Trade, Talk, Spaces, etc.).
4. **Transparent System Bars**: `themes.xml` status bar color must remain `@android:color/transparent`.
5. **No Fixed Top Paddings**: Never use hardcoded top paddings for status bars; use `statusBarsPadding()`.

---

*Last Updated: 2026-05-20 11:45*

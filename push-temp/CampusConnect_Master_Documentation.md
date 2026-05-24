# CampusConnect: Master Project Documentation

**Project Name**: CampusConnect  
**Version**: 1.5.0 (UI & Backend Standardized)  
**Platform**: Android (Native)  
**Developer**: [TREASURE]  
**Date**: April 27, 2026

---

## Table of Contents
1.  [Application Specification](#application-specification)
2.  [Design & Mechanics](#design-mechanics)
3.  [Presentation Guide](#presentation-guide)
4.  [Development History (Log)](#development-history)
5.  [Technical Implementation Highlights](#technical-implementation)

---

<a name="application-specification"></a>
## 1. Application Specification

### 1.1 Core Architecture & Tech Stack
- **Language**: Kotlin 1.9+
- **UI Framework**: Jetpack Compose (Material 3)
- **Backend**: Supabase (Auth, Database, Real-time PostgREST)
- **Design Pattern**: Single Activity architecture with Composable navigation.
- **Edge-to-Edge**: Full system bar integration using `enableEdgeToEdge()`.

### 1.2 Visual Identity
- **Primary Color**: SageGreen (`#84A98C`)
- **Accent Color**: DeepGreen (`#2D6A4F`)
- **Theme Support**: Dynamic Light/Dark mode transitions.
- **Launcher Icon**: Adaptive icon with SageGreen background and centered White olive logo.

---

<a name="design-mechanics"></a>
## 2. Design & Mechanics

### 2.1 The Navigator (FloatingLogoNav)
The primary navigation component is a glassmorphic floating pill that toggles between a compact logo mode and an expanded menu.
- **Expanded state**: Shows Home, Spaces, Trade, Talk, and Identity.
- **Collapsed state**: Displays the brand logo with a 180-degree rotation animation.

### 2.2 Ghost Preview Protocol
A specialized interaction pattern where long-pressing a post item renders a full-screen, edge-to-edge overlay.
- **Immersive Drawing**: Uses `FLAG_LAYOUT_NO_LIMITS` to draw behind the status and navigation bars.
- **Thematic Inversion**: The preview background is PureBlack (Dark) or PureWhite (Light) to isolate the content.

---

<a name="presentation-guide"></a>
## 3. Presentation Guide (For Lecturers)

### 3.1 Innovation Points
- **Consolidated Campus Economy**: Integration of a textbook/gear marketplace directly into a social feed.
- **Student Privacy (Alias Protocol)**: A system-wide toggle allowing students to communicate via official names or chosen aliases.
- **Zero-Latency Feed**: Use of Supabase real-time subscriptions for immediate announcement updates.

### 3.2 Demo Flow
1.  **Splash**: Show the breathing logo animation.
2.  **Home Feed**: Demonstrate long-press "Ghost Preview".
3.  **Marketplace**: Show "CampusTrade" with its stylized Lobster typography.
4.  **Admin Dashboard**: Explain how Cavendish University Zambia manages the system via the React-based web panel.

---

<a name="development-history"></a>
## 4. Development History (Recent Log)

### [2026-04-27] - Final Polish & Standardization
- **Standardized Headers**: Fixed "campus" typography at 32sp across all modules.
- **Notch Coverage**: Implemented `FLAG_LAYOUT_NO_LIMITS` for the Ghost Preview.
- **Launcher Refresh**: Updated the app icon to the new Sage Green identity.
- **Admin Recovery**: Restored Supabase connectivity for the web dashboard.

---

<a name="technical-implementation"></a>
## 5. Technical Implementation Highlights

### 5.1 The Ghost Preview Overlay (Kotlin/Compose)
```kotlin
// Example of how we achieved true edge-to-edge in the overlay
val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
SideEffect {
    dialogWindow?.let { win ->
        win.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
        win.statusBarColor = Color.TRANSPARENT
        win.navigationBarColor = Color.TRANSPARENT
    }
}
```

### 5.2 Supabase Client Configuration
```kotlin
object SupabaseClient {
    private const val SUPABASE_URL = "https://ulemsckmztvfjmihplmc.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable_..." // Public Key
    
    val client = createSupabaseClient(SUPABASE_URL, SUPABASE_KEY) {
        install(Postgrest)
        install(Auth)
    }
}
```

---
*End of Documentation.*

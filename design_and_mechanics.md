# CampusConnect - Design & Mechanics

### 3. Header System & Branding
- **Stylized Typography**: All screen headers follow the "campus[context]" pattern.
  - "campus": FontWeight.Black, Theme-Aware Color (Black/White).
  - "[context]": Variable style, SageGreen (#84A98C).
- **Branding**:
  - Main Logo: `logo_olive` (Sage Green) used for collapsed navigation and splash/loading states.
  - Launcher Icon: Adaptive icon with Sage Green (`#84A98C`) background and centered White olive logo.
  - Secondary Colors: SageGreen used for icons, interactive indicators (dots), and primary buttons.

### 4. Layout & Motion
- **Home Feed Scroll**: Uses a sibling Box layout (Header + Feed) with `IntOffset` translation. Content padding ensures the first feed item starts below the header but scrolls "underneath" it without background gaps.
- **Theme Logic**: Managed via `forceDarkMode(themeMode)` utility in `MainActivity.kt`. Supports "System", "Light", and "Dark" preferences.

## 1. Navigation Behavior
### `FloatingLogoNav` V20 — "Glass Navigator"
- **Position**: Bottom-right by default (Bottom-center in Direct mode).
- **Visual Style**: Glassmorphic — semi-transparent background with a subtle border. Adapts to light/dark theme.
  - Light: `Color(0xFFF9F9FB).copy(alpha = 0.95f)` with `Color.Black.copy(alpha = 0.12f)` border. Icons are `Color.Black` (active) and `Color.Black.copy(alpha = 0.60f)` (inactive).
  - Dark: `Color(0xFF1C1C1E).copy(alpha = 0.85f)` with `Color.White.copy(alpha = 0.08f)` border. Icons are `SageGreen` (active) and `Color.White.copy(alpha = 0.50f)` (inactive).
- **Icons (Professional)**:
  - Home: `Outlined.Home` / `Filled.Home`
  - Spaces: `Outlined.Explore` / `Filled.Explore`
  - Trade: `Outlined.Storefront` / `Filled.Storefront`
  - Talk: `Outlined.Forum` / `Filled.Forum`
  - Identity: `Outlined.AccountCircle` / `Filled.AccountCircle`
  - Selected icons use the **Filled** variant in SageGreen; inactive use **Outlined** in muted tint.
  - Each icon has a small label below it (9sp).
- **Interaction**:
    - **Tap Logo (collapsed)**: Logo rotates 180° and the nav pill expands.
    - **When Expanded**: Logo is replaced by a `KeyboardArrowDown` chevron icon (the "hide navigation" sign). The chevron also rotates 180° when pressed to collapse.
    - **Selection**: Changing tabs updates `selectedItem` and adds to `navigationHistory`.
- **Modes**:
    - **Logo Mode**: Compact 64dp circle showing `logo_olive` (light) or `logo_white` (dark).
    - **Direct Mode**: Persistent glass pill at the bottom. Main content applies `padding(bottom = 80.dp)`.

## 2. Layout Structure
### Header Standardization
- **Padding**: All main screens (Home, Spaces, Trade, Talk, Identity) use a uniform header padding: `start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp`.
- **Alignment**: This ensures the "campus" brand text and secondary word sit on a consistent horizontal line across all tabs, starting near the top of the screen below the status bar.
- **Typography**:
  - `campus`: Always `FontWeight.Black`, `FontFamily.Default`, `32.sp`. Theme-adaptive color (White/Black).
  - Secondary Word: Unique fonts applied for style (`32.sp` for alignment):
    - `connect`: `Serif Italic` (Standard)
    - `trade`: `Cursive` (Lobster Style)
    - `identity`: `Cursive` (Dope Style)
    - `spaces`: `SansSerif Thin`
    - `talk`: `Serif Italic`

## 3. Interaction Patterns
### Ghost Preview (Long Press)
- **Trigger**: Long-press on any feed item (Announcement or Event).
- **Behavior**:
- **Visuals**: Full-screen edge-to-edge overlay. Uses `FLAG_LAYOUT_NO_LIMITS` to ensure 100% coverage across the notch, time, and navigation area on devices like Pixel 3 XL. Background is solid (PureBlack/White) to ensure no bleed-through from status bar icons.
- **Dismissal**: Tap anywhere or click the close icon.

### Premium Post Card (SystemFeedCard)
- **Structure**:
  - **Header**: Avatar (Initials/Image), Author Name, Metadata (Time/Location), and Type Badge (Announcement/Event/Election).
  - **Content**: Title (Outfit font, Black/White), Body text (Gray), and Media (AsyncImage with 20dp rounding).
  - **Engagement Row**: Features a premium "Share Post" button using system `Intent`. "Like" and "Comment" buttons were removed as per core design updates.
  - **Utility Row**: Horizontal row of full-width/icon buttons for Save (Bookmark), Calendar (Add to Calendar), and Map (View Location).
- **Selector Mechanics**: Small horizontal lists (Categories/Conditions) use a `Row` with `.horizontalScroll(rememberScrollState())` to ensure stable Composable context during dynamic interaction.

### CampusTrade Mechanics (Premium Market)
- **Gallery Viewer**: High-fidelity horizontal pager for multiple product images with indicator dots.
- **Dynamic Spec Forms**: Context-sensitive forms that adapt to categories and product conditions (e.g., specific faults field for faulty items).
- **Direct Contact Intent**: Direct system intents for phone calls (`tel:`) and WhatsApp (`https://api.whatsapp.com/send?phone=`) to enable instant student commerce.
- **Attribute Visualization**: Clean specification rows with horizontal dividers for brand, model, and category data.

- **Interactions**:
  - **Like**: Toggles state and performs haptic feedback.
  - **Share**: Launches system share Intent.
  - **Long Press**: Triggers Ghost Preview.
  - **Image Long Press**: Triggers Full Image Overlay.

### Identity Switcher
- **Trigger**: Tap the badge/at-symbol toggle in the Profile header.
- **Visuals**: A sliding pill toggle.
- **Logic**: Switches display between `full_name` (Official) and `@username` (Alias).

## 3. Layout Structure
- **Global Backgrounds**:
    - Light: `PureWhite` (`#FFFFFF`)
    - Dark: `SystemDark` (`#141416`)
- **Typography Hierarchy**:
    - **Mega Headings**: `FontWeight.Black`, negative letter spacing.
    - **Sub-tags**: Monospace look with wide letter spacing.

## 4. Animation Rules
- **Transitions**: All screen transitions use `AnimatedContent` with `slideInHorizontally` and `slideOutHorizontally`. The direction of the slide is determined by the screen index (forward/backward).
- **State Changes**: Use `animateDpAsState` or `animateColorAsState` for smooth property transitions.
- **Springs**: Favor `Spring.DampingRatioMediumBouncy` for interactive elements.

## 5. Routing Logic (Sealed Class System)
- **Structure**: Screens are defined via a `Screen` sealed class (`Home`, `Spaces`, `Trade`, `Talk`, `Identity`).
- **Persistence**: `currentScreen` state is managed in `MainActivity` and preserved across recompositions.
- **Back-Stack**: A list of `Screen` objects is maintained in `navigationHistory` (max 10). Pressing "Back" pops the last screen from the history.
- **Transitions**: Horizontal sliding animation based on index comparison:
  - Higher index -> Slide from right.
  - Lower index -> Slide from left.

## 6. Landing Page Mockup Simulator Mechanics
- **Virtual Smartphone Layout**: Rendered within a titanium chassis mimicking premium modern device ergonomics. Employs hardware button bezels (power, volume) on the outside of the viewport area.
- **Navigation Ingress**: Switching primary navigation tabs instantly closes all open sub-screens and active overlays to avoid UI stack collision.
- **Sub-Screen Slide-in Panels**: Sliding panels (`.sub-screen`) transition into view using `transform: translateX(0)` with a bouncy cubic-bezier timing (`transform 0.4s cubic-bezier(0.16, 1, 0.3, 1)`).
- **Sheet Overlays**: Bottom sheets (`.demo-sheet`) slide upwards from the bottom using `transform: translateY(0)` with a spring transition, accompanied by an absolute backdrop overlay that fades in.
- **Web Audio Engine**: Lazily initialized `AudioContext` synthesizes tone waves dynamically (sinusoidal and triangular frequencies) for tap feedback, success clicks, message chime progressions, and active alarm sirens.
- **Haptic Synthesis**: Utilizes standard browser vibration API patterns matching simulated state changes.
- **Dynamic Insertion Flows**: Composing posts or listing trade items prepends live DOM elements to mock feeds instantly.
- **Simulated Chat Loops**: Outgoing user messages trigger a delayed simulated incoming response (1.2s timeout) with active sound indicator chimes.
- **SOS Siren sweeps**: Countdown is cancelled on button exit. Upon reaching zero, the state loops triangular sirens (alternating between 880Hz and 440Hz at 300ms intervals) until dismissed.


# PLAN.md — KMP Dashboard Mobile App

**Source of truth:** `assets/Dashboard-Mobile-App.png` (510×980, dark theme, single dashboard screen).
**Logical canvas:** 360 dp × 720 dp portrait (scaled from the reference mock-frame, which includes a phone bezel).

## 1. Visual inventory

### 1.1 Design tokens (locked)

| Token | Value | Notes |
| --- | --- | --- |
| `color.background` | `#1B232E` | Page background (dark navy) |
| `color.surface` | `#1B232E` | Surface = background (flat) |
| `color.onSurface` | `#FFFFFF` | Primary text |
| `color.onSurfaceMuted` | `#9AA3AE` | Secondary text (KPI lorem) |
| `color.divider` | `#2A3340` | Hairlines (unused in current screen but reserved) |
| `color.donut.segment1` | `#2F6FA6` | Blue, 17% |
| `color.donut.segment2` | `#E6783A` | Orange, 13% |
| `color.donut.segment3` | `#6E40C9` | Purple, 20% |
| `color.donut.segment4` | `#E8B935` | Yellow, 9% |
| `color.donut.segment5` | `#D33D4F` | Red, 23% |
| `color.donut.segment6` | `#3FA9A6` | Teal, 18% |
| `color.category.family` | `#D33D4F` | Red |
| `color.category.purchases` | `#3FA9A6` | Teal |
| `color.category.food` | `#E6783A` | Orange |
| `color.category.personal` | `#2F6FA6` | Blue |
| `color.category.entertainment` | `#6E40C9` | Purple |
| `color.category.transport` | `#E8B935` | Yellow |
| `radius.donut.outer` | 105 dp | Donut outer radius |
| `radius.donut.inner` | 62 dp | Donut hole — fits balance label |
| `space.screen.horizontal` | 20 dp | |
| `space.section` | 28 dp | Between donut → KPI tiles → categories |
| `space.gridGutter` | 16 dp | Between category cells |
| `type.titleLarge` | 22 sp / Medium | "Dashboard" header |
| `type.balance` | 28 sp / SemiBold | "$5,639" |
| `type.donutLabel` | 14 sp / SemiBold | "17%" segment labels (white) |
| `type.bodySmall` | 11 sp / Regular | KPI lorem text |
| `type.categoryLabel` | 13 sp / Medium | "Family", "Food", etc. |

### 1.2 Screen layout (top → bottom)

1. **Status bar simulation (mock only):** "12:00" left, wifi + signal + battery cluster right. **Not implemented in app chrome** — the real Android status bar serves this role.
2. **App bar:** centered title "Dashboard"; trailing overflow icon (three vertical dots). No nav-up.
3. **Donut chart:** 6 segments rendered as arcs, gap ≈ 2 dp between segments, percentages drawn at segment centroids. Centre cavity holds `$5,639` (balance).
4. **KPI row:** two equal-width tiles. Each tile = small bar-chart glyph (multi-color bars) above two lines of lorem text ("Solum facilis ne vim, tractatos petentium").
5. **Category grid:** 3 columns × 2 rows. Each cell = colored line-art icon (≈48 dp) above category label. Order: Family, Purchases, Food, Personal, Entertainment, Transport.

## 2. Component inventory

| Component | Responsibility | Inputs |
| --- | --- | --- |
| `DashboardTopBar` | Title + overflow icon | `onMenuClick: () -> Unit` |
| `BalanceDonut` | Renders 6 arc segments + percentage labels + centre balance | `segments: List<DonutSegment>`, `balance: Money` |
| `KpiTile` | Bar-glyph + 2-line caption | `KpiTileModel` |
| `KpiRow` | Two `KpiTile` side-by-side | `tiles: List<KpiTileModel>` (size = 2) |
| `CategoryCell` | Icon + label | `Category` |
| `CategoryGrid` | 3×2 grid of cells | `categories: List<Category>` (size = 6) |
| `DashboardScreen` | Vertical column wiring all of the above | `DashboardState`, `(DashboardIntent) -> Unit` |

## 3. Navigation map

Single-screen MVP. The overflow menu (`onMenuClick`) emits `DashboardIntent.OpenMenu` which the host can listen for; nav graph holds one destination `dashboard`. Category-cell tap emits `DashboardIntent.OpenCategory(id)` — currently logged only; no second destination ships in this build (documented in `DECISIONS.md` D-006).

## 4. State model (DashboardState)

```kotlin
data class DashboardState(
    val isLoading: Boolean,
    val balance: Money,                 // e.g. Money(amountMinor = 563900, currency = "USD")
    val donut: List<DonutSegment>,      // 6 segments, sum of percent = 100
    val kpis: List<KpiTileModel>,       // 2 tiles
    val categories: List<Category>,     // 6 categories
    val error: String?,
)
```

Intents: `Load`, `Refresh`, `OpenMenu`, `OpenCategory(id)`, `Retry`.
Reducer is pure; effects (fetching) are isolated in `DashboardStore`'s use-case calls.

## 5. Inferred requirements (not in screenshot, decided here)

| Inference | Decision |
| --- | --- |
| Currency symbol | USD (`$`) — matches screenshot literal |
| Number locale | en-US grouping (`5,639`) |
| Status bar | Use system status bar; mock chrome shown in the reference is **not** part of the app |
| Pull-to-refresh | Not in screenshot → not implemented in v1 (logged D-007) |
| Empty / error states | Implemented as overlay over `DashboardScreen` (loading shimmer / error banner) — required by Clean+MVI rigor even if not in the mock |
| Dark mode only | Yes — only dark theme exists; no light theme in v1 (D-008) |
| Localization | English only; strings live in `Strings.kt` (commonMain) for future i18n |
| Accessibility | Min tap target 44 dp; semantic labels on icons; donut segment role = informational image with description |
| Right-side overflow action | Opens a bottom sheet placeholder (logs intent) — kept minimal (D-006) |

## 6. Data layer (mock-first)

`DashboardRepository` interface in `commonMain`. Single implementation `FakeDashboardRepository` returns deterministic fixtures matching the screenshot exactly. The integration boundary to a real EmiratesNBD wealth backend is reserved for follow-up work outside this gate set.

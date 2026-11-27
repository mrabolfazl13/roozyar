# Roozyar — Design System & Experience Review

> A Persian-first, right-to-left personal planning app built around calm momentum, not productivity pressure.

## 1. Design direction

**Modern Editorial + Soft Premium + Minimal Organic.**

Roozyar borrows the hierarchy of a printed magazine (large Persian display type, generous margins, eyebrow labels, asymmetric emphasis) and the material warmth of paper (off-white canvas, ink typography, muted lavender, mint and amber). Surfaces are soft, rounded and layered; motion is slow enough to feel intentional. Nothing resembles a default Material admin panel.

Principles:

1. **One clear next step.** Every screen has a single visual focal point and a contextual action.
2. **Warm utility.** Data is dense only where comparison matters; everywhere else it is allowed to breathe.
3. **Persian-first, not translated.** Numerals, dates, line height, punctuation, icon direction and reading order are designed for Persian from the start.
4. **Quiet feedback.** Undo over warnings, inline validation over modal failures, haptics over loud color.
5. **Local by default.** The interface never promises cloud sync; privacy is part of the product story.

## 2. Visual tokens

All tokens live in `ui/theme/Tokens.kt` and are exposed through `RoozyaarTheme.colors`.

| Token | Light | Dark | Role |
|---|---|---|---|
| `background` | `#F5F2EB` | `#0F1015` | warm paper / night canvas |
| `surface` | `#FFFDF9` | `#1B1D25` | sheets and elevated cards |
| `card` | `#FFFDF9` | `#1B1D25` | primary card face |
| `cardElevated` | `#FFFFFF` | `#242631` | floating elements |
| `ink` | `#1B1C28` | `#F3F0E8` | primary text |
| `muted` | `#74737D` | `#9B9AA6` | secondary text |
| `primary` | `#38386C` | `#BDB9F2` | brand, buttons, links |
| `lavender` | `#A495D9` | `#B3A5EA` | goals, reflection |
| `mint` | `#4FCFAD` | `#5DD6B5` | completion, growth |
| `emerald` | `#2E9B76` | `#6BD3AD` | success text and icons |
| `amber` | `#D49A43` | `#E0AE61` | attention, medium priority |
| `coral` | `#D96359` | `#EE7D72` | overdue, destructive |
| `heroStart` | `#25254D` | `#242441` | hero gradient start |
| `heroEnd` | `#403D7B` | `#38355F` | hero gradient end |
| `onHero` | `#F7F4FF` | `#F7F4FF` | text on hero |
| `outline` | `#E4DED4` | `#30323D` | strong border |
| `outlineSoft` | `#EEE9E0` | `#292B35` | dividers |

Accent choices (`AccentChoice`) shift the primary family to indigo, lavender, mint or amber while preserving contrast and the warm neutral foundation.

### Typography

- Family: **Vazirmatn** (Regular, Medium, SemiBold, Bold), bundled with OFL license.
- Display / headline / title / body / label scale defined in `Type.kt`; line heights are expanded for Persian diacritics and descenders.
- User font scale: 0.9×, 1.0×, 1.1×, 1.2×; clamped to 0.85–1.3 for safety.
- Persian digits are used everywhere, including dates, durations, counts and version numbers.

### Spacing, radius, elevation

- Base rhythm: 4 dp; common gaps 8 / 12 / 16 / 20 / 24 / 32.
- Screen gutter: 20 dp. Card padding: 14–20 dp. Section separation: 20–24 dp.
- Radii: inputs 17 dp, cards 20–24 dp, heroes 26–30 dp, sheets 30 dp, pills circular.
- Elevation is expressed through tone and a soft border rather than heavy shadows.

## 3. RTL & localization rules

- `LocalLayoutDirection` is forced to `Rtl` inside `RoozyaarTheme`; the app never depends on device locale.
- Icons with direction (chevrons, back) are mirrored or chosen in reading direction.
- `LocalLayoutDirection` is not used to flip numbers; Jalali dates are generated directly.
- Jalali conversion is a dependency-free 33-year break algorithm, validated against 1403-01-01, 1403-12-30 and 1404-01-01.
- Time pickers store ASCII `HH:mm` in the database and render Persian digits at the edge only.

## 4. Screen map and signature layouts

| Screen | Primary job | Signature |
|---|---|---|
| Dashboard | Orient the day | Editorial greeting, gradient hero with daily ring, quick tiles, habit strip, living timeline with “now” marker, goal and focus cards, quote |
| Tasks | Decide what to do next | Metric tiles, search, filter chips, grouped sections, custom swipe-to-delete with undo |
| Task detail | Capture or edit a commitment | Full-bleed title field, schedule card, priority dots, category flow, optional goal link, destructive dialog |
| Calendar | See time spatially | Jalali month grid with task markers, month metrics, selected-day list, custom creation sheet |
| Habits | Protect a daily rhythm | Weekly progress ring, adherence metrics, 7-day matrix, habit cards with streaks |
| Habit detail | Shape the ritual | Emoji/color/target pickers, 30-day tappable grid, streak/best records |
| Goals | Keep the longer arc visible | Progress hero, horizon grouping, active/archive toggle, editorial goal cards |
| Goal detail | Break a destination into steps | Progress hero, date and category fields, milestone editor, archive/delete |
| Notes | Keep loose thoughts | Masonry-like two-column grid, search, tags, pinned section, color cards |
| Note editor | Write without friction | Borderless title, quiet metadata bar, word count, pin/color/delete, back-safe persistence |
| Focus | Start one timed session | Presets 15/25/50, large ring, countdown, pause/reset, session history |
| Statistics | Notice patterns without judgment | 7/30-day switch, focus hero with sparkline, bar chart, completion/adherence cards, best day |
| Profile | Personal identity and shortcuts | Avatar and editable name, lifetime numbers, badges, grouped settings rows |
| Settings | Control the product | Profile summary, General / Data / About groups, demo-data and clear-all confirmations, privacy card |
| Notification settings | Choose when Roozyar may speak | Master switch with Android 13 permission flow, task/habit/weekly toggles, quiet hours, time picker, test notification |
| Appearance | Make it feel like home | Live preview card, theme segmented control, four accent swatches, font-size control, reduce motion, haptics, reset |
| Backup & restore | Own the data | Gradient hero, record counts, create/copy JSON, open or paste restore, import result |
| About | Build trust | Gradient logo masthead, product story, feature list, privacy promise, font credit, GitHub link |

## 5. Key journeys

### First launch
1. Empty database triggers a single seed transaction with realistic tasks, habits, goals, notes and focus sessions.
2. A `hasSeeded` flag is stored separately so clearing all data does not silently recreate samples.
3. Dashboard opens with today’s state, not an onboarding carousel.

### Capture → complete → undo
1. FAB opens a custom bottom sheet offering task, habit, goal or note.
2. Task form validates the title inline, defaults to today, allows Jalali date/time, priority, category and goal link.
3. Saving returns to the previous context; the task appears in dashboard/timeline and tasks list.
4. Toggling completion updates metrics, streaks and charts immediately.
5. Swipe-to-delete removes optimistically and shows a snackbar with undo for several seconds.

### Habit ritual
1. Habit list shows weekly target and today’s state.
2. Tap toggles today’s log; the streak recomputes from persisted logs.
3. Habit detail exposes a 30-day grid for correcting history and editing the ritual.

### Goal momentum
1. Goal hero shows average progress and active horizon.
2. Milestones are edited as a list; progress is derived from completed milestones, never typed manually.
3. Archiving keeps history without cluttering the active view.

### Focus session
1. Choose 15/25/50 minutes; the timer stores an absolute `endAt` so backgrounding does not drift.
2. Completion or manual stop writes a real `FocusSession` row.
3. Statistics and dashboard sparkline update from those rows.

### Backup / restore
1. Export builds a complete JSON document from live state.
2. `CreateDocument` writes a user-chosen file; copy-to-clipboard is available as a fallback.
3. Restore accepts a picked file or pasted text, validates the app marker, replaces all tables in one transaction, then refreshes state.

### Notifications
1. Master switch requests `POST_NOTIFICATIONS` on Android 13+ and explains denied state instead of failing silently.
2. Daily reminder is scheduled with `AlarmManager.setInexactRepeating` at the chosen time; quiet hours move 22:00–07:00 to 07:00.
3. Weekly report is scheduled for Friday 19:00 when enabled.
4. Boot receiver restores schedules after restart; a test notification validates the channel.

## 6. State matrix

| State | Where it appears | Treatment |
|---|---|---|
| Loading | App start | Local data resolves synchronously; brief background only, no blocking spinner |
| Empty | Tasks, habits, goals, notes, stats, calendar day | `RoozyaarEmptyState` with contextual icon, explanation and primary action |
| Search empty | Tasks, notes | Query-aware empty state with clear-search action |
| Full list | All collections | Lazy lists/grids, grouped sections, stable keys |
| Limited data | Dashboard timeline, recent notes, focus history | “View all” path; never fake filler rows |
| Completed | Tasks, goals, habits | Strikethrough/muted title, progress and check state, remains reachable |
| Archived | Goals | Separate toggle; history preserved |
| Validation error | Task title, habit/goal/note fields | Inline red helper under the specific field, save remains in context |
| Permission error | Notification settings | Amber warning card, “Open settings” fallback, master switch stays off |
| Restore error | Backup | Dialog with human-readable reason; existing data preserved by transaction rollback |
| Destructive confirmation | Task/habit/goal/note, clear all, demo data | Custom dialog with explicit consequence and danger action |
| Undo | Task deletion | Snackbar action restores the row |
| Success | Save, restore, backup, test notification | Snackbar or result dialog with concrete outcome |

## 7. Motion and haptics

- Page transitions: 220 ms fade in / 160 ms fade out; suppressed when “reduce motion” is enabled.
- Bottom sheets: spring slide with scrim fade; reduced motion falls back to a 90 ms fade.
- Dialogs: fade + 0.95 scale; reduced motion fades only.
- Progress rings and bars animate once per state change; values are announced through visible labels.
- Press feedback: subtle scale and container tone; haptics on primary actions and bottom navigation.
- Haptic and reduce-motion preferences are persisted and surfaced in Appearance.

## 8. Accessibility review

**Implemented**

- Forced RTL and Persian numerals for predictable reading order.
- Scalable Vazirmatn typography; font size setting is applied at the theme level.
- Contrast-checked palette: ink on paper, onHero on hero, danger on light/dark surfaces.
- Semantic roles for switches (`Role.Switch`) and task checkboxes (`Role.Checkbox`), with state descriptions.
- Content descriptions on icon-only controls; decorative icons have `null` descriptions.
- Minimum 48 dp touch targets for primary controls; 44–56 dp rows for settings.
- Text fields include visible labels, placeholders, helper/error text and keyboard actions.
- No color-only status: completion also uses check marks and strikethrough; priority uses label + dot.
- Destructive actions always require a second, explicit confirmation.
- Reduce-motion and haptics preferences.

**Limits / next pass**

- Canvas charts expose visible labels but no full screen-reader table; a future pass can add a semantics summary per range.
- Dynamic type beyond 1.2× is clamped; very large accessibility font sizes need a dedicated layout audit.
- No device-level TalkBack or switch-access session was possible in this environment.

## 9. Design review

**What works**

- The product has a distinct voice: warm paper, deep indigo heroes and soft mint feedback are consistent across all 18 screens.
- Each top-level screen earns its own composition instead of reusing one card list.
- Data density is appropriate: tasks and calendar favor scanning; dashboard and goals favor reflection.
- Persian craft is visible in typography, numerals, date logic, copy tone and RTL navigation.
- Destructive and irreversible actions are guarded; routine actions stay quick.

**Trade-offs**

- No cloud account keeps the product private and fast, but backup is manual by design.
- Sample data accelerates first-run comprehension; the separate `hasSeeded` flag prevents it from becoming a trap.
- Custom components increase control and identity but require ongoing accessibility review as Compose evolves.

**Recommended next iteration**

1. Device QA on a 360 dp phone and a large foldable; tune hero heights and bottom-sheet max height.
2. Add semantics summaries for charts and a TalkBack pass on every interactive custom component.
3. Add optional home-screen widget and deep links for today’s tasks.
4. Consider a weekly review screen that turns the Friday notification into a guided reflection.

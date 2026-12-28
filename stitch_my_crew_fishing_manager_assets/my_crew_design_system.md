---
name: "MY CREW — Maritime Finance"
description: "An Android-first maritime financial management design system built for Indian fishermen and boat owners, prioritizing outdoor legibility, trust, and one-handed clarity."
---

## Overview

MY CREW is a mobile-first financial ledger and crew management system designed for Indian fishermen and fishing boat owners. The interface communicates trust, financial accuracy, and calm reliability in bright outdoor coastal environments. Every screen follows a structured **Corporate / Modern** clarity-first aesthetic: crisp white cards on a cool sea-mist canvas, anchored by deep maritime navy for primary totals and high-contrast semantic accents for income, advances, and balances.

## Colors

The palette preserves the exact **MY CREW** brand colors while pairing them with accessible foreground tones and soft tonal containers for bright-sunlight legibility.

- **Primary Navy (`#0A3D62`):** Anchors the splash screen, primary financial highlight card, active navigation states, and primary actions.
- **Secondary Blue (`#1565C0`):** Drives secondary highlights, interactive links, and crew income indicators.
- **Light Blue (`#74B9FF`):** Provides soft active indicators, selection borders, and subtle maritime accents.
- **Surface & Cards (`#F5F8FC` / `#FFFFFF`):** Cool off-white canvas paired with pure white cards and `#E5EAF1` hairline borders.
- **Semantic Status:** Green (`#16A34A`) for payable balances and savings, Orange (`#F59E0B`) for advances and expenses, Red (`#DC2626`) for destructive actions and excess advance warnings.

```yaml
colors:
  primary: "#0A3D62"
  on-primary: "#FFFFFF"
  primary-container: "#CFE5FF"
  on-primary-container: "#001D34"
  primary-tint: "#E9F1FF"
  secondary: "#1565C0"
  on-secondary: "#FFFFFF"
  secondary-container: "#D6E3FF"
  on-secondary-container: "#001B3D"
  light-blue: "#74B9FF"
  on-light-blue: "#001D35"
  light-blue-soft: "#E9F1FF"
  success: "#16A34A"
  on-success: "#272727"
  success-container: "#C5FFC8"
  on-success-container: "#002109"
  success-text: "#006E2D"
  warning: "#F59E0B"
  on-warning: "#2A1700"
  warning-container: "#FFEEDE"
  on-warning-container: "#472A00"
  warning-text: "#855300"
  error: "#DC2626"
  on-error: "#FFFFFF"
  error-container: "#FFEDEA"
  on-error-container: "#410002"
  error-text: "#BA1A1A"
  light:
    surface: "#F5F8FC"
    surface-card: "#FFFFFF"
    surface-subtle: "#EDF1FA"
    on-surface: "#172B4D"
    on-surface-variant: "#475569"
    outline: "#64748B"
    outline-variant: "#E5EAF1"
```

## Typography

**Mulish** anchors headlines and large Rupee totals with clean geometric authority, while **Instrument Sans** keeps labels, crew names, and financial descriptions crisp at small mobile sizes. **Spline Sans Mono** is reserved for record numbers and PIN inputs. Telugu copy (for "In Words" and Customer Support) renders cleanly alongside the Latin scale.

```yaml
typography:
  display-lg:
    fontFamily: "Mulish"
    fontSize: 36px
    fontWeight: 800
    lineHeight: 42px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Mulish"
    fontSize: 30px
    fontWeight: 800
    lineHeight: 36px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Mulish"
    fontSize: 24px
    fontWeight: 700
    lineHeight: 30px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Mulish"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 26px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Mulish"
    fontSize: 18px
    fontWeight: 700
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Mulish"
    fontSize: 16px
    fontWeight: 700
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 500
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.3px
  mono-md:
    fontFamily: "Spline Sans Mono"
    fontSize: 13px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0.4px
```

## Layout & Spacing

The layout uses a **Fluid Grid** on Android smartphones (`390px` baseline) with generous `16px` page margins and `12px`–`16px` grid gaps, expanding cleanly to 2–3 column grids on Android tablets (`768px+`). All spacing strictly follows an 8-point grid (with a `4px` micro-step for tight icon-label pairs). Bottom navigation bars reserve `88px` of bottom content padding so primary actions and totals are never obscured.

```yaml
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 24px
  2xl: 32px
  section: 24px
  page-margin: 16px
```

## Elevation & Depth

Cards sit on a cool `#F5F8FC` ground with crisp `1px` `#E5EAF1` borders and subtle, low-opacity ambient shadows (`0 2px 8px rgba(10, 61, 98, 0.05)`) rather than heavy drop shadows. The primary Full Amount hero card uses deep `#0A3D62` contrast to establish immediate hierarchy without decorative clutter.

## Shapes

Corner radii are tuned per component tier so touch targets feel approachable yet structured:

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  button: 12px
  input: 12px
  profile: 14px
  card: 16px
  dialog: 18px
  full: 9999px
```

## Motion & Micro-interaction

Transitions are lightweight, immediate, and touch-responsive. Button presses, card selections, and checkbox toggles respond within `100ms`, while bottom sheets and confirmation dialogs decelerate smoothly over `220ms`. Nothing loops or bounces unnecessarily.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone of voice:** Direct, respectful, and reassuring. Use plain English (and natural Telugu where configured) suited for working boat owners and fishermen. Avoid financial jargon.
- **Capitalisation:** Title Case for screen headers and navigation labels; Sentence case for helper copy, descriptions, and empty states; UPPERCASE sparingly for compact metric labels (`FULL AMOUNT TOTAL`, `SETTLED`, `EXCESS ADVANCE`).
- **Terminology:** Always use **Record** (not "Entry" or "Log"), **Crew** (not "Staff" or "Employees"), **Advance** (not "Loan"), and **Remaining Payable** (never display negative payable amounts—show `SETTLED` at zero or `EXCESS ADVANCE` when over-advanced).
- **Numbers & Dates:** Format all currency in Indian Rupee grouping (`₹1,50,000`, `₹25,000`) with `tabular-nums`, and dates as `DD/MM/YYYY`.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Modal** → `@components/modal.html` — `modal-standard`, `modal-alert`, `modal-drawer`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`

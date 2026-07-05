---
name: Organic Minimalism
colors:
  surface: '#f7f9ff'
  surface-dim: '#d1dbe8'
  surface-bright: '#f7f9ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#edf4ff'
  surface-container: '#e4effd'
  surface-container-high: '#dfe9f7'
  surface-container-highest: '#d9e3f1'
  on-surface: '#121d26'
  on-surface-variant: '#414940'
  inverse-surface: '#27313c'
  inverse-on-surface: '#e8f2ff'
  outline: '#717970'
  outline-variant: '#c0c9be'
  surface-tint: '#2e6a3e'
  primary: '#135229'
  on-primary: '#ffffff'
  primary-container: '#2f6b3f'
  on-primary-container: '#a9e9b2'
  inverse-primary: '#96d5a0'
  secondary: '#58605a'
  on-secondary: '#ffffff'
  secondary-container: '#dce5dc'
  on-secondary-container: '#5e6760'
  tertiary: '#723800'
  on-tertiary: '#ffffff'
  tertiary-container: '#964b00'
  on-tertiary-container: '#ffd1b3'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#b1f2ba'
  primary-fixed-dim: '#96d5a0'
  on-primary-fixed: '#00210b'
  on-primary-fixed-variant: '#125128'
  secondary-fixed: '#dce5dc'
  secondary-fixed-dim: '#c0c9c0'
  on-secondary-fixed: '#151d18'
  on-secondary-fixed-variant: '#404942'
  tertiary-fixed: '#ffdcc6'
  tertiary-fixed-dim: '#ffb784'
  on-tertiary-fixed: '#301400'
  on-tertiary-fixed-variant: '#713700'
  background: '#f7f9ff'
  on-background: '#121d26'
  surface-variant: '#d9e3f1'
typography:
  display-lg:
    fontFamily: Inter
    fontSize: 48px
    fontWeight: '600'
    lineHeight: 56px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '600'
    lineHeight: 40px
    letterSpacing: -0.01em
  headline-lg-mobile:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
  headline-md:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '500'
    lineHeight: 32px
  body-lg:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '400'
    lineHeight: 28px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  label-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
    letterSpacing: 0.01em
  label-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  base: 8px
  xs: 4px
  sm: 12px
  md: 24px
  lg: 48px
  xl: 64px
  gutter: 24px
  margin: 24px
  container-max: 1200px
---

## Brand & Style

This design system is built upon a foundation of "Organic Minimalism"—a philosophy that blends the precision of modern SaaS interfaces with a warm, naturalistic palette. It is designed for users who value focus, clarity, and a sense of calm during their digital workflows.

The aesthetic prioritizes intentionality over decoration. It leverages generous whitespace, a sophisticated off-white base to reduce eye strain, and a soft botanical green as the primary anchor. The emotional response should be one of quiet confidence and reliability, avoiding the sterile coldness often found in pure-white minimalist systems.

## Colors

The palette is anchored by an off-white background to create a "paper-like" feel, providing a softer canvas than pure white. 

- **Primary Green:** Used for high-emphasis actions, active states, and brand signatures.
- **Secondary Green:** Functions as a subtle background for chips, light-duty buttons, or selected list items.
- **Warning Tones:** Reserved for alerts or critical updates, using a soft orange and peach pairing to remain visible without being aggressive.
- **Neutrals:** A deep navy-gray ensures high legibility for text, while a cool gray is used for supporting metadata.

## Typography

The design system utilizes **Inter** for all roles to maintain a clean, systematic look. The type hierarchy emphasizes vertical rhythm and legibility.

- **Headlines:** Use Semi-Bold (600) for high-level titles and Medium (500) for secondary headers. Slightly negative letter-spacing is applied to larger sizes to keep words cohesive.
- **Body:** Standard body text is set at 16px with a generous 1.5x line height to ensure comfortable reading of long-form content.
- **Labels:** Small labels use a slightly heavier weight (600) or uppercase styling to distinguish them from body content at a glance.

## Layout & Spacing

The layout follows a **Fluid Grid** model with a max-container width of 1200px. A 12-column system is used for desktop, collapsing to 4 columns on mobile.

- **Desktop (1024px+):** 24px margins and 24px gutters.
- **Tablet (768px - 1023px):** 24px margins and 16px gutters.
- **Mobile (Up to 767px):** 16px margins and 16px gutters.

Spacing relies on a geometric progression. Use `md` (24px) for standard padding inside cards and `lg` (48px) for vertical section spacing to maintain the minimalist feel.

## Elevation & Depth

Hierarchy is established through **Tonal Layering** supplemented by **Ambient Shadows**.

1.  **Level 0 (Background):** The `#FAF8F2` cream surface.
2.  **Level 1 (Surface/Cards):** Pure white `#FFFFFF` with a very soft, diffused shadow (0px 4px 20px rgba(0,0,0, 0.04)). Borders in `#E5E7EB` are used as the primary separator.
3.  **Level 2 (Overlays/Modals):** Pure white with a more defined shadow (0px 12px 32px rgba(0,0,0, 0.08)) to indicate interaction priority.

Avoid heavy dark shadows or aggressive gradients. Depth should feel like natural paper stacked on a desk.

## Shapes

The design system utilizes a "Large Rounded" shape language to appear approachable and modern.

- **Standard Elements:** Inputs and small buttons use a 16px radius (`rounded-md` equivalent).
- **Large Elements:** Cards and primary containers use a 24px radius (`rounded-xl`).
- **Interactive States:** On hover, surfaces may subtly lift, but the corner radius remains constant.

## Components

### Buttons
- **Primary:** Solid `#2F6B3F` background with white text. High-contrast, 16px corner radius.
- **Secondary:** Solid `#EAF3EA` background with `#2F6B3F` text. Used for supporting actions.
- **Ghost:** Transparent background with `#1F2933` text; active only on hover with a light gray tint.

### Cards
Cards are the primary container unit. They must use the `#FFFFFF` surface color, 24px corner radius, and the Level 1 shadow. Padding should never be less than 24px (`md`).

### Input Fields
Inputs use a white background, 16px radius, and a 1px border of `#E5E7EB`. On focus, the border transitions to the primary green `#2F6B3F` with a soft 2px outer glow.

### Chips/Tags
Small, rounded-pill indicators. Default state uses `#EAF3EA` background with `#2F6B3F` text. Warning states use `#FFF3E8` background with `#E9822B` text.

### Lists
List items should be separated by a 1px `#E5E7EB` border. Ensure high vertical padding (16px) to maintain the airy, clean aesthetic.
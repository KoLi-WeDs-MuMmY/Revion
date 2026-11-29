---
name: Neo-Analog Studio Instrumentation
colors:
  surface: '#f7fafd'
  surface-dim: '#d7dadd'
  surface-bright: '#f7fafd'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f1f4f7'
  surface-container: '#ebeef1'
  surface-container-high: '#e5e8eb'
  surface-container-highest: '#e0e3e6'
  on-surface: '#181c1e'
  on-surface-variant: '#5b4038'
  inverse-surface: '#2d3133'
  inverse-on-surface: '#eef1f4'
  outline: '#8f7067'
  outline-variant: '#e4beb3'
  surface-tint: '#ae3200'
  primary: '#ae3200'
  on-primary: '#ffffff'
  primary-container: '#ff5a1f'
  on-primary-container: '#541400'
  inverse-primary: '#ffb59e'
  secondary: '#5a5f67'
  on-secondary: '#ffffff'
  secondary-container: '#dee3ec'
  on-secondary-container: '#60656d'
  tertiary: '#994700'
  on-tertiary: '#ffffff'
  tertiary-container: '#e96f00'
  on-tertiary-container: '#4a1f00'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#ffdbd0'
  primary-fixed-dim: '#ffb59e'
  on-primary-fixed: '#3a0b00'
  on-primary-fixed-variant: '#852400'
  secondary-fixed: '#dee3ec'
  secondary-fixed-dim: '#c2c7d0'
  on-secondary-fixed: '#171c23'
  on-secondary-fixed-variant: '#42474f'
  tertiary-fixed: '#ffdbc8'
  tertiary-fixed-dim: '#ffb68b'
  on-tertiary-fixed: '#321200'
  on-tertiary-fixed-variant: '#753400'
  background: '#f7fafd'
  on-background: '#181c1e'
  surface-variant: '#e0e3e6'
typography:
  display-lg:
    fontFamily: Space Grotesk
    fontSize: 44px
    fontWeight: '700'
    lineHeight: 48px
    letterSpacing: -0.03em
  display-lg-mobile:
    fontFamily: Space Grotesk
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 36px
    letterSpacing: -0.025em
  headline-lg:
    fontFamily: Space Grotesk
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 34px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Space Grotesk
    fontSize: 22px
    fontWeight: '600'
    lineHeight: 28px
    letterSpacing: -0.015em
  headline-sm:
    fontFamily: Space Grotesk
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
    letterSpacing: -0.01em
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
    letterSpacing: 0em
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
    letterSpacing: 0.005em
  body-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
    letterSpacing: 0.01em
  label-caps:
    fontFamily: JetBrains Mono
    fontSize: 11px
    fontWeight: '700'
    lineHeight: 14px
    letterSpacing: 0.12em
  label-micro:
    fontFamily: JetBrains Mono
    fontSize: 9px
    fontWeight: '700'
    lineHeight: 12px
    letterSpacing: 0.14em
  mono-metric-lg:
    fontFamily: JetBrains Mono
    fontSize: 36px
    fontWeight: '700'
    lineHeight: 40px
    letterSpacing: -0.02em
  mono-metric-md:
    fontFamily: JetBrains Mono
    fontSize: 22px
    fontWeight: '700'
    lineHeight: 26px
    letterSpacing: -0.01em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 0.875rem
  gutter-desktop: 1.5rem
  margin: 1rem
  margin-desktop: 2rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 0.875rem
  space-lg: 1.25rem
  space-xl: 1.75rem
  space-2xl: 2.5rem
---

## Brand & Style

This design system synthesizes **tactile skeuomorphic industrial audio hardware** with crisp, structural modernist typography, drawing direct physical inspiration from Dieter Rams' Braun atelier equipment, Teenage Engineering's pocket precision units, and vintage vacuum-tube studio compressors like the Minicomp U2. 

The aesthetic is built around a stark, deliberate juxtaposition:
- An exterior chassis constructed from matte-beaded, light anodized aluminum, cool injection-molded plastics, machined panel seams, and physical mechanical elements (concave rotary dials, perforated dot-matrix speaker grilles, and tactile mechanical keycaps).
- Deeply recessed, high-contrast dark instrumentation glass reminiscent of backlit CRT bays and warm vacuum-tube chambers, radiating luminous filament amber, incandescent oranges, and phosphor ivory readouts.

The design targets audio engineers, producers, hardware enthusiasts, and discerning prosumers who demand software that feels weighted, calibrated, and physically tangible. Every touch target carries kinetic resistance: physical depth, top specular bevels, grounded underside drop rims, and spring-damped press compression. Monospace instrumentation type and tracked silkscreened annotations reinforce precision laboratory calibration rather than ephemeral software styling.

## Colors

The color palette operates as a physical material stack composed of three distinct domains:

### 1. The Chassis (Light Anodized Aluminum & Matte Enclosure)
- **Primary Chassis Deck (`#ECEEEF` / `#E2E5E8`)**: Matte anodized surface wash. Used for faceplates, card bodies, and top surfaces.
- **Recessed Well & Shaded Bezel (`#D8DCE0` / `#CFD4DA`)**: Recessed chassis wells, lower control bays, and inactive dial tracks.
- **Machined Hairline Seam (`#B1B7C0` / `#A7AFB9`)**: Crisp 1px to 1.5px architectural panel separations, borders, and tactile keycap perimeters.
- **Engraved Gunmetal Ink (`#282D34` / `#474D56`)**: Screen-printed chassis annotations, dial ticks, and primary typography outside dark displays.

### 2. The CRT & Vacuum-Tube Chamber (High-Contrast Recessed Display)
- **Recessed Glass Core (`#0E0906` to `#141416`)**: Deep, low-reflectance vintage tube glass and display ground.
- **Filament Underglow (`#231309` to `#42210D`)**: Radial warmth emitted from active vacuum-tube heating elements and illuminated meter bays.
- **Signal Filament Orange (`#FF5A1F` / `#FF661A`)**: Primary focal point, active VU meter needle core, and active state highlights.
- **Tube Amber Glow (`#FF7A00` / `#FFAE42`)**: Illuminated secondary indicators, tube bloom, and glowing backlit switches.
- **Phosphor Ivory (`#FFEBD0`)**: Razor-sharp digital timecode, level markings, and dial numerals set within dark CRT windows.

### 3. Functional Status & Feedback
- **Signal Emerald (`#4ADE80`)**: Tube ready state, clock lock, calibrated audio signal verification.
- **Clipping Coral (`#F87171`)**: Signal distortion warning, peak overload, and destructive command states.
- **Obsidian Dark Surface (`#15151B`)**: Secondary floating docking structures and tactical bottom toolbars.

## Typography

The typography strategy reflects precision audio testing instruments, pairing structural sans headings with humanist interface text and strict technical monospace annotations.

### Typographic Roles
1. **Instrument Headlines (`Space Grotesk`)**: Bold, geometrically grounded letterforms with tight negative letter-spacing for model numbers, module titles, and architectural category headers.
2. **Body & Control Descriptions (`Inter`)**: Neutral, neutral-contrast geometric sans offering clean reading comfort in parameter explanations, presets, and inspector panels.
3. **Telemetry & Chassis Silkscreens (`JetBrains Mono`)**: Strict tabular monospace numbers (`font-variant-numeric: tabular-nums`) to prevent horizontal jitter during live audio level fluctuations, live timer countdowns, and dB metering. All equipment chassis labels, rotary parameter scales, and mode badges must be rendered in tracked, capitalized monospace.

## Layout & Spacing

The layout model is governed by an architectural modular grid reminiscent of multi-unit rack equipment. Control groups are divided into physical "chambers" and "decks" separated by hairline channels.

### Layout Rhythm
- **Modular 4px Base Unit**: Spacing scales strictly along `4px` increments (`4px`, `8px`, `14px`, `20px`, `28px`).
- **Tactile Control Density**: Touch points prioritize 48px minimum touch clearance while visually maintaining dense hardware groupings (e.g., dial arrays with 10px–14px gap separations).
- **Three-Tier Hardware Hierarchy**:
  1. **Top Bezel Strip**: Power LED status, unit designation (`MINICOMP U2`), calibration mode, and utility toggles.
  2. **Recessed Display Well**: Amber-illuminated CRT meter bay housing analog needle sweeps, dB graduation tick marks, and phosphor digital timers.
  3. **Lower Tactile Deck**: Potentiometer rotary dials on the left quadrant, acoustic perforated grille and mechanical backlit keycaps on the right quadrant.

### Breakpoints & Fluid Adaptation
- **Mobile (Portrait, <600px)**: Single-column vertical rack stack with `1rem` (16px) margins. Display window height scales between 130px and 160px.
- **Tablet & Landscape (600px - 1024px)**: Dual-bay layout. Left bay houses the large display instrumentation; right bay houses parameter controls, matrix speakers, and auxiliary channel strips with `1.5rem` (24px) gutters.
- **Desktop (>1024px)**: Center-grounded master console with max-width containment (1120px) surrounded by an anodized neutral desk surface.

## Elevation & Depth

This design system rejects flat, untextured surfaces in favor of **tactile skeuomorphic physical modeling**, capturing how light rakes across stamped metal, injection-molded keycaps, and recessed display bezels.

### 1. Extruded Plastic Keycaps & Hardware Buttons
- **Top Specular Edge**: A 1px inset highlight (`rgba(255, 255, 255, 0.85)`) on the upper edge indicates direct overhead studio lighting.
- **Cast Bottom Rim**: A 2px to 3px solid under-bevel (`#B1B7C0` on light keys; `#B33200` on orange active keys) grounds the button against the chassis.
- **Ambient Footprint**: Low-radius, high-density drop shadow: `0 4px 6px -1px rgba(0, 0, 0, 0.18), 0 2px 4px -1px rgba(0, 0, 0, 0.12)`.
- **Depressed State**: On tap/press, scale compresses to `0.96`, top highlight dims, bottom rim drops to 0px, and the component translates 2px downward.

### 2. Recessed CRT Screen Well
- Visual depth is achieved through an inverse shadow technique:
- **Outer Well Rim**: A 1.5px crisp perimeter border (`#1A1817`).
- **Inner Shadow Trench**: `inset 0 6px 12px rgba(0, 0, 0, 0.75), inset 0 1px 3px rgba(0, 0, 0, 0.9)`.
- **Optical Glass Reflection**: A diagonal 15-degree subtle gradient sheen (`rgba(255, 255, 255, 0.04)`) overlaid across the CRT display.

### 3. Concave Rotary Dials
- Rotary dials feature an off-center radial gradient simulating a machined, dished metallic thumb well:
- Silver Dials: `#FFFFFF` highlights transitioning smoothly down to `#C4CAD2` and shaded `#9EA5AF`.
- Orange Glowing Dials: Radial burst from `#FF984A` through `#FF590A` to dark amber `#8C2200`.
- Outer socket well features an inset perimeter shadow to simulate an indented chassis housing.

### 4. Backlit Amber Filament Glow
Active components (VU needles, power switches, illuminated vacuum tubes) cast an authentic optical bloom:
- **Glow Diffusion**: Multi-stage drop shadows: `0 0 8px rgba(255, 122, 0, 0.6), 0 0 24px rgba(255, 90, 31, 0.35)`.

## Shapes

The shape grammar is directly derived from precision-tooled audio hardware:

- **Enclosure Chassis**: Stamped outer chassis corners use heavy `1.5rem` to `1.75rem` (24px–28px) radii, giving the entire device the rounded, cast-aluminum weight of a handheld field unit.
- **Instrument Wells & CRT Screens**: Interior cutouts and display apertures use a balanced `0.875rem` (14px) radius, framed by mechanical bezels.
- **Physical Keycaps**: Switches and transport triggers employ softened squircle geometry (`0.75rem` / 12px radius) with distinct edge bevels.
- **Rotary Dials & Speaker Perforations**: Strict circular geometry (`50%` radius). Dial indicator pips and acoustic speaker holes are circular dots arranged in concentric matrix grids.
- **Filter Pills & State Badges**: Full pill caps (`6.25rem` / 100px radius) for parameter chips, selector strips, and mode indicators.

## Components

### 1. Transport Keycaps & Push Buttons
- **Physical Keycap**: Rounded rectangular buttons (minimum 48px height) with light grey matte fill (`#ECEEEF`), 1.5px border (`#B1B7C0`), and 2px grounded bottom rim (`#9EA5AF`). Labels are uppercase `JetBrains Mono` at `11px` with `0.12em` letter spacing.
- **Backlit Active State (Illuminated Switch)**: When activated, keycap faceplate transforms to an intense luminous amber-orange gradient (`#FF7A00` to `#FF5A1F`), bottom rim becomes `#A73500`, label switches to phosphor white (`#FFFAF5`), and the button emits a warm outer filament glow.

### 2. Concave Rotary Dial Potentiometers
- **Dial Housing**: Recessed 48px to 56px circular well (`#23272D`).
- **Knob Face**: Off-center radial gradient creating a concave, sunken tactile depression.
- **Pointer & Graduations**: A radial 2px indicator pip (in high-visibility orange `#FF5A1F` or machined gunmetal `#282D34`). Flanked by calibrated silkscreen dot increments and min/max parameter values (`-12`, `0`, `+12`) set in `label-micro` typography.

### 3. Recessed CRT / Vacuum-Tube VU Meter
- **Chamber Foundation**: Deep dark container (`#0E0906`) with an amber gradient wash (`#42210D`) radiating from the lower tube socket.
- **Curved Meter Arc**: Radial scale featuring engraved tick lines from `-30dB` to `+6dB`, with values past `0dB` tinted in clipping coral (`#F87171`).
- **Luminous Meter Needle**: Ultra-thin 1.5px needle pivoting along an 84-degree arc, rendered in glowing orange (`#FFAE42`) with a multi-layered amber drop shadow.
- **Digital Counter Readout**: Centered phosphor ivory (`#FFEBD0`) tabular numerical readouts.

### 4. Acoustic Dot-Matrix Speaker Grille
- Recessed 44px to 64px circular disc in dark cast iron (`#262A30`).
- Perforated by concentric rings of circular holes (e.g., 6, 12, 18 apertures) punched through the surface with dark inset drop shadows (`#0E1013`).

### 5. Chips, Selectors & Toggle Switches
- **Toggle Switches**: Machined miniature toggle lever with vertical throw. Up position shows orange mechanical collar highlight; down position reveals dark neutral collar.
- **Filter Pills**: Pill-shaped badges with subtle anodized border. Unselected: `#E2E5E8` chassis fill with `#474D56` text. Selected: `#FF5A1F` accent tint with glowing amber micro-dot.

### 6. Chassis Cards & Enclosures
- Layered module panels with 1px border (`#B1B7C0`), 16px to 20px internal padding, and an embossed or debossed silkscreened header in `label-caps` (`MINICOMP U2`, `INPUT GAIN`, `DYNAMIC THRESHOLD`).
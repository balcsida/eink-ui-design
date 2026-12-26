# Designing User Interfaces for E-Ink: A Sourced Rulebook for an AI Design Skill

The right approach for an e-ink design skill is to treat the screen as a **bistable, reflective, slow, mostly 1-bit surface where every change costs a waveform**. In practice that means four things. Design pages, not feeds. Use pure black on white with solid borders. Move state into text, shape and position. Keep anything that changes small, grouped and black-and-white so the controller can use its fast DU/A2 modes, and schedule a clearing GC16-class refresh every N fast updates. Everything else in this report follows from that model. The sources broadly agree on it: E Ink's own waveform documentation, the Onyx BOOX SDK, Waveshare's panel FAQs, TRMNL's framework, KOReader and EinkBro, plus the three guides the user supplied. The exact numbers are vendor-, panel- and temperature-specific, so the skill should state them as defaults to tune, not as laws.

## TL;DR

- **Core model:** e-paper holds an image with zero power, but every change is a timed voltage waveform. Under E Ink's 25 °C/85 Hz reference conditions these run from ~120 ms for 1-bit A2 to ~450 ms for 16-grey GC16/GL16, and up to seconds for colour pigment panels. Fast modes leave ghosting that only a clearing (flashing) refresh removes. Update cost is the **bounding box** of what changed.
- **Design rules that follow:** no hover, animation, spinners, shadows, transparency or infinite scroll. Use pure black on white for content, greys only for large flat areas, and solid borders. Body text should be at least 16–18 px on the web or 14 sp on Android BOOX. Touch targets should be at least 48 px/dp (Onyx allows 36 dp in the screen centre). Use pagination, numeric "3 of 8" progress, inverted-button tap feedback, debounced input, and fixed-width slots for volatile numbers.
- **Platform levers:** CSS `@media (update: slow), (monochrome)` (useful, but not reliably reported by real e-reader browsers). On Onyx Android: `EpdController.invalidate(view, UpdateMode.GC)`, `setViewDefaultUpdateMode(view, UpdateMode.REGAL)`, `EpdDeviceManager.setGcInterval(n)` and `TouchHelper.setRawDrawingEnabled()`. On embedded panels: GxEPD2 `setPartialWindow()` with a full refresh every ~5–10 partials and, per Waveshare, refresh intervals of 180 s or more on panels without partial-refresh support. Supernote exposes **no public refresh API** to third-party apps; its official extension route is a React Native plugin SDK (`sn-plugin-lib`).

## Key Findings

1. **Physics drives everything.** The image layer is microcapsules of charged pigment in fluid. It is bistable: the image persists with no power. Switching time is dominated by pigment migration, not electronics. Grey levels need multi-frame waveforms calibrated per panel batch and per temperature, which is why panels ship with a `.wbf` waveform file and why the same code looks different at 5 °C than at 25 °C (epaper-components.dev partial-refresh guide).\[1\]
2. **Waveform modes are the real "frame rate."** E Ink's documentation (VB3300 kit manuals; the IT8951 enum docs, which mirror E Ink's spec) gives DU at 260 ms (black/white only, no flash, for pen, menus and typing), GC16 at 450 ms (16 greys, flashing, best quality, clears ghosting), GL16 at 450 ms (16 greys, reduced flash, anti-aliased text on white), and A2 at 120 ms (black/white only, for page-turn and simple animation). All are measured at 25 °C and 85 Hz.\[2\]\[3\]\[4\]
3. **The dirty rectangle is the unit of cost.** A controller updates a rectangle. Two small changes at opposite corners cost a full-page update, and if any pixel in the rectangle needs grey, the fast 1-bit mode is unavailable for the whole rectangle (epaper-components.dev).\[1\]
4. **Ghost management is mandatory.** Sources converge on "full/clearing refresh every N partials". Waveshare says to clear "after 5 partial refreshes" on some panels and "typically every 5–10 updates" in its ESP32 tutorial. epaper-components.dev says "commonly every 10 to 50 partial updates, tuned by eye".\[1\] BOOX firmware defaults to "a full refresh every 5 or 15 operations".\[5\]\[6\]\[7\]\[8\] The Onyx demo uses `setGcInterval(5)`.\[9\]
5. **Colour does not lift the constraints.** Kaleido 3 is a colour filter over a mono film; E Ink's April 2022 launch release specifies "16 levels of grayscale and 4096 colors… a black and white resolution of 300ppi, and a color resolution of 150ppi," and contrast is lower. Gallery 3/ACeP uses pigments; E Ink's Gallery 3 launch release (Business Wire, April 2022) gives "350 milliseconds (ms)" for black and white, "500 ms" fast colour, "750-1000 ms" standard and "1500 ms" best colour. Spectra 6 is signage-only: six colours and, per E Ink's product page, "Up to 200 pixels per inch (PPI)" and a "Typical contrast ratio: 30:1 (Depending on panel size)", with full refreshes of ~12 s (datasheet) to 25–35 s on large panels, usually with no partial refresh.
6. **Published vendor UI guidance is thin but consistent.** Onyx's official Eink-Develop-Guide covers 16-grey black/white, no transparent layers, page-based loading, no scroll or drag animation, fonts at least 14 sp, and icons of at least 36 dp in the centre and 48 dp at the edges.\[10\] Ratta/Supernote publishes developer docs for its React Native plugin system but no UI style guide that I found.\[11\] E Ink publishes waveform and mode guidance, not UI guidelines.

## 1. Display physics and the refresh model

**What a designer needs to know**
- **Bistable:** a static screen costs nothing; changing it costs time, energy and visible artefacts. Lock screens and sleep screens persist indefinitely without power, so use them (withintent.com).\[12\]
- **Reflective:** contrast depends on ambient light. epaper-components.dev puts typical contrast at 12:1–16:1 in good light, degrading as the room dims.\[13\] Treat this as a secondary estimate: E Ink datasheet contrast varies by film, and Spectra 6 claims ~30:1.\[14\]
- **Full vs partial refresh:** a full (clearing) refresh drives pixels through black and white before settling, which is the familiar flash. It removes residual charge. A partial refresh updates only changed pixels in a window without flashing, but leaves residue that accumulates.\[5\]\[15\]\[16\]
- **Ghosting** is "unresolved charge and pigment that a fast waveform did not have the time to settle. The only cure is a clearing waveform" (epaper-components.dev).\[1\] Waveshare adds a hardware warning: never refresh partially forever, or ghosting gets "more and more serious, or even damage[s] the screen."\[6\]
- **Update rhythm:** do not queue updates faster than the panel settles. epaper-components.dev suggests no more than ~4 Hz on DU-class modes; faster updates leave the UI "permanently mid-transition."\[1\]
- **Temperature:** all published timings are at 25 °C. Particles move more slowly in the cold, so devices store temperature-compensated waveform tables and real update times get longer (inkframe.net summarising E Ink's AF waveform spec).\[17\] Colour signage panels like Spectra 6 are typically rated 0–50 °C.\[18\] The skill should say "expect slower, ghostier updates in cold environments," not give a formula. I found no primary per-degree data.

### Waveform / update-mode reference

| Mode | Grey levels | Typical update (25 °C, 85 Hz) | Flash / ghosting | Intended use | Vendor aliases (approximate) |
|---|---|---|---|---|---|
| INIT | n/a (clears to white) | ~2,000 ms | Flashes repeatedly; leaves none | Boot or unknown state only; apps should never trigger it | — |
| GC16 | 16 | 450 ms (field reports 450–750 ms, up to 700–1,200 ms on some devices) | Flashes (full inversion); clears ghosting | Full-quality images, clearing refresh | Onyx `UpdateMode.GC`; Kindle/Kobo "full refresh"; BOOX "HD" plus Full Refresh |
| GL16 | 16 | 450 ms | Minimal flash; slight residue | Anti-aliased text on white | Basis of "Regal"-family page turns |
| GLR16 / GLD16 (REGAL) | 16 | ~450 ms | Reduced flash, extra processing to reduce artefacts | E-reader page turns without flashing | Onyx `UpdateMode.REGAL` / `REGAL_D`; Kindle/Kobo "Regal" |
| DU | 2 (any grey to black or white) | 260 ms | No flash; low-to-moderate residue | Tap feedback, pen, menus, cursor, checkboxes | Onyx `UpdateMode.DU` |
| DU4 | 4 | ~290 ms | No flash; moderate ghosting | Fast 4-grey menus | — |
| A2 | 2 | 120 ms | No flash; medium-to-high, accumulating ghosting; needs a later GC16 | Scrolling, page flicking, crude animation, video | Onyx `UpdateMode.ANIMATION` / `ANIMATION_X`; BOOX "Fast/Ultrafast" or older "A2/X" modes |

Notes: E Ink's tables put GL16 and GC16 at the same time, with GL16 differing in flash, not speed. GC16 is described as "flashy" by E Ink's kit manual,\[3\] but one secondary glossary (inkframe.net) labels it "very little" flashing.\[17\] Trust E Ink's description. Onyx's internal `UpdateMode` enum (reflected by KOReader's launcher) also lists `GU`, `GU_FAST`, `ANIMATION_QUALITY`, `ANIMATION_MONO`, `GC4`, `DU_QUALITY` and `HAND_WRITING_REPAINT_MODE`.\[19\] Their exact waveform mapping is not publicly documented in anything I could read, so the skill should not claim specifics for them.

**User-facing vendor modes**
- **BOOX (current firmware):** HD ("good display effect, suitable for general text reading"), Balanced ("heavier ghosting, suitable for quickly skimming"), Fast ("heavy detail loss, suitable for browsing webpages") and Ultrafast ("heavier detail loss, suitable for playing videos"). Older models use Normal/Speed/A2/X. B/W models also offer Regal. Modes are set per app in the E-Ink Center / EinkWise, together with a "system full screen refresh frequency" that defaults to every 5 or 15 operations. Dragging a page uses speed mode by default (BOOX user manuals).\[8\]\[20\]
- **Kindle/Kobo:** "full refresh every page / every N pages" corresponds to GC16-like refreshes; Regal is the reduced-flash page turn (secondary sources; the mapping is approximate).\[21\]
- **Supernote (Chauvet OS):** firmware added an "Auto Refresh" setting (3.22.31), later defaulted it to Disabled while optimising page-turn refresh (3.24.38), and fixed "abnormal screen refreshes … during writing and erasing" (3.32.46). The documented manual full refresh is a sidebar swipe.\[22\]\[23\]
- **reMarkable Paper Pro (Canvas Color, based on Gallery 3, 11.8", 2160×1620, 229 PPI):** reviewers report colour-change flashing and yellow/green ghosting on some units, and a community patch triggers full clears on page turns and after menus with a ~400 ms debounce.\[14\]\[24\]\[25\] Treat both as community-reported, not vendor-stated.

### Dark mode / white-on-black

Evidence is mostly practitioner-level, but it is consistent. A full black background turns every update into a large dark-pixel change, which "ghosts and refreshes badly" (one developer's Kindle fix note).\[26\] Android dark themes "invert colors in ways that look worse on E Ink than a plain white background" (Note Air 4 C review).\[27\] KOReader treats night mode as a first-class case with a **separate full-refresh rate for night mode**.\[28\] **Recommendation:** default to black-on-white and do not auto-follow the OS dark theme on e-ink. If you offer an inverted mode, make it an explicit user setting, keep it pure 1-bit, and pair it with its own (more frequent) clearing-refresh cadence.

## 2. Colour e-paper

| Technology | How colour is made | Colour count | Resolution | Refresh | UI consequence |
|---|---|---|---|---|---|
| Kaleido 3 (most colour e-readers and tablets) | RGB colour filter array over a mono Carta film | 4,096; 16 greys | 300 PPI mono, 150 PPI colour (Kaleido Plus was 100 PPI) | Mono as fast as a mono panel; colour slower (secondary sources: ~500–800 ms) | Colour is half-resolution and muted, so never use colour for fine text or thin lines. Contrast is lower because the filter absorbs light. |
| Gallery 3 / ACeP (reMarkable Paper Pro, Bigme Galy) | Cyan, magenta, yellow and white pigments in every pixel | "Up to 50,000" (ACeP, per E Ink engineers); 20,000 on Paper Pro per reMarkable's spec page ("Can render 20,000 colors") | 300 PPI colour and mono (panel spec); 229 PPI on Paper Pro | 350 ms B/W; 500 ms fast colour; 750–1,000 ms standard; 1,500 ms best; 30 ms pen update claimed | Colour changes flash and may ghost with a colour tint. Batch colour changes and prefer mono UI chrome. |
| Spectra 6 (signage, Inkplate, Seeed, Good Display) | Multi-pigment, 6 colours (B, W, R, Y, G, Blue); invidis reported an 8-colour upgrade in 2025, and E Ink announced "E Ink Spectra 6 9-color" (nine base colours) in November 2026 | 6 native, more via dithering | Up to 200 PPI; e.g. 31.5" 2560×1440 at 94 PPI | ~12 s (13.3" datasheet), ~19–30 s on 7.3"–13" kits, 25–35 s on 31.5" | Static content only. Usually no partial refresh (GxEPD2's author says 6/7-colour controllers have neither partial window addressing nor partial refresh). |
| 3-colour B/W/R or B/W/Y | Extra pigment | 3 | Varies | Slow full refresh; minimum 180 s interval advised | Use the accent colour for one category or alert only. |

**Colour rules**
- **Design mono first and use colour only redundantly.** A colour tint should reinforce a label that already carries the meaning. This covers monochrome panels, poor light and colour-blind readers at once (epaper-components.dev).\[13\]
- **Expect muted, shifted colour.** A colour chosen on a monitor "will arrive muted and slightly shifted."\[13\] Increase saturation and contrast before output, and preview on the device.
- **Use a small palette of ink-native colours.** On limited palettes TRMNL's framework snaps hues "to the closest ink." On B/W/R panels "every hue prints red, so blue and green stop reading as separate categories."\[29\] Pick categories from the panel's native inks.
- **Dither for intermediate shades on pigment panels.** Spectra 6 can gain about seven extra apparent colours with 50 % dithering between native inks (Adafruit blog).\[30\] But dithering adds texture, so never dither text.

## 3. Visual design rules

**Colour, grey and contrast**
- Use **pure black on pure white for anything that must be read**. Use greys only for large flat areas (zebra stripes, disabled surfaces) and never for text or thin lines. Never encode meaning in the difference between two greys (epaper-components.dev).\[13\]
- Panels commonly offer **16 grey levels**, and they are not perceptually even. A 40 % and a 55 % grey can merge in dim light.\[13\] On 1-bit or 2-bit targets (TRMNL OG: 1-bit or 4 greys) greys become dither patterns, so "a rule can read as gray."\[31\]\[32\]
- Onyx says to use black and white (16-level grey) as the main colours and keep state-change colours within the 256-level grey scale.\[10\]
- **Grey in a region that changes forces the slow waveform; grey outside it costs nothing.** Keep volatile regions pure B/W.\[1\]

**Borders, shadows, gradients, transparency**
- **Use solid borders instead of light-grey rules:** "Two solid pixels beat four grey ones."\[13\]
- **Avoid drop shadows, layered or 3D looks and gradients:** limited greyscale makes them look poor (withintent.com).\[12\] TRMNL removes soft shadows on e-readers because "they look like grey stains on an e-ink screen" (logic-puzzles PR).\[33\]
- **No transparent layers over images or text** (Onyx).\[10\] Supernote plugin authors render solid backgrounds ("anti-transparency") for better e-ink visibility.\[34\]
- For categories, use **hatched fills, double borders and solid blocks**. These "survive photocopying, which is roughly what 1-bit rendering is."\[13\]

**Icons and images**
- Use high-contrast black-and-white icons (EinkBro's stated design choice), vector graphics, and no hairline strokes.\[35\] Filled or heavy-outline icons survive 1-bit thresholding better than thin outlines. That is an inference from the anti-hairline rule, not a sourced measurement.
- For photos on 1-bit targets, **contrast-stretch, then dither** (e.g. Floyd–Steinberg, as one TRMNL plugin does server-side).\[36\] For 16-grey panels, pre-quantise to 16 levels so the controller does not have to. KOReader exposes dithering options and flashes on pages with images by default, because images ghost more than text.\[28\]\[37\]

**Typography**
- **Size:** web body text at least 16–18 px ("a floor, not a ceiling") per epaper-components.dev.\[13\] Android/BOOX fonts at least 14 sp per Onyx.\[10\] TRMNL-oriented guidance says bold sans at 14 px or more on its 800×480 1-bit panel.\[38\]
- **Weight:** avoid hairline or 200-weight faces.\[13\] Onyx says embedded fonts should be bold where possible.\[10\] withintent.com says "avoid thin, serif fonts. Go with thicker, sans-serif ones."\[12\]
- **Serif vs sans (disputed):** epaper-components.dev says serifs work well on high-DPI (~300 PPI) panels for long-form text,\[13\] and TRMNL tooling recommends Georgia.\[39\] withintent.com prefers thick sans. Reconciliation: on 300 PPI 16-grey reading surfaces, a sturdy serif is fine for body text. On low-PPI, 1-bit or small embedded panels, and for UI labels, use a heavier sans.
- **Measure and alignment:** 60–75 characters per line via `max-width` in `ch`; left-align, because justified text without hyphenation opens rivers.\[13\]
- **Anti-aliasing trade-off:** anti-aliased edges are grey pixels, so frequently updated text (clocks, counters) should be rendered **without** anti-aliasing to keep the fast 1-bit waveform available.\[13\] Static reading text can keep anti-aliasing and use GL16/Regal.
- **Volatile numbers:** use `font-variant-numeric: tabular-nums` plus a `min-width` slot so "9 → 10" does not reflow neighbours and grow the dirty rectangle.\[13\]

**Layout and density**
- Use fixed regions with stable positions and group things that change together. Avoid layouts that rescale (long filenames, FABs overlapping content), and never draw content outside the viewport (withintent.com).\[12\]\[13\]
- Keep the UI simple. E-ink devices often have weak hardware, and complex UIs become sluggish.\[12\]

## 4. Interaction design rules

- **No hover.** `:hover` never matches, so tooltips, hover-revealed actions and hover underlines are lost information. Put state in visible, semantic attributes: `aria-selected`, `aria-checked`, `data-active`. Show focus with `:focus-visible { outline: 3px solid; outline-offset: 2px }`.\[13\]
- **Touch targets:** at least 48 px (epaper-components.dev).\[13\] Onyx: icons at least 36×36 dp in the central area and at least 48×48 dp at the edges.\[10\] A missed tap costs "a full second of confusion before any feedback arrives."\[13\]
- **Tap feedback:** acknowledgement takes ~150–300 ms. Invert only the pressed control (a DU-friendly 1-bit change), never re-render the containing panel. Debounce at the input layer so repeated taps don't queue replays.\[13\]
- **Progress:** for anything longer than ~1 s, show numeric or step progress ("3 of 8"). An incrementing bar is fine; a spinner is not.\[12\]\[13\] No skeleton shimmer.
- **Pagination over scrolling:** design "like a comic book" with static, separate pages.\[12\] Load more page by page (Onyx).\[10\] Where scrolling is unavoidable, move one row, column or page at a time (withintent.com).\[12\] Provide page-up/page-down controls, edge-tap zones and **hardware volume or page-turn key** mapping, as EinkBro does.\[35\]\[40\] Pinch-to-zoom is acceptable.\[12\]
- **Avoid rapid screen changes:** no live-search suggestions, slide-out drawers, drag-and-drop, carousels or animated transitions.\[12\] Use explicit submit, full-page menus and move-up/move-down buttons.
- **Text entry:** minimise the on-screen keyboard (slow refresh, poorer touch, weak hardware). Prefer pickers, presets, handwriting, or offloading to a companion device.\[12\]
- **Navigation:** use a persistent, fixed navigation bar. withintent.com's note-device concept uses Back, Home, New note and Recents, with Recents limited to the last four files.\[12\] Keep toolbars in fixed positions so they never trigger large redraws.
- **Notifications:** avoid them or make them persistent status lines. Many e-ink users chose the device to escape interruptions (withintent.com).\[12\]
- **Sleep and lock screens:** the image persists at zero power, so show something useful (cover, agenda, last page).\[12\] Supernote's "Last Viewed Page" sleep screen still flashes on sleep and wake to clear ghosting, which shows the trade-off.\[41\]
- **Batching:** "Batch on a clock, not on an event." A dashboard polling four endpoints should paint once when all four answer.\[1\]

### Anti-pattern → replacement

| Anti-pattern | Why it fails on e-ink | Replacement |
|---|---|---|
| Spinner / indeterminate loader | Continuous animation = continuous refresh | Step counter "3 of 8", incrementing bar, static "Loading…" text |
| Skeleton shimmer | Animated grey gradients | Static placeholder text or outline boxes |
| Infinite scroll / momentum scroll | Constant partial updates, smear | Pagination, "Page X of Y", load-more button, page keys |
| Carousel / auto-advancing slides | Animation, off-viewport content | Paged list or grid with explicit next/previous |
| Hover tooltip or hover-revealed actions | No hover exists | Inline labels, always-visible actions, info button opening a page |
| Toast / snackbar that auto-dismisses | Two refreshes, easy to miss | Persistent status line or inline message until dismissed |
| Drag-to-reorder / drag-and-drop | Needs continuous positional feedback | Move up/down buttons, "Move to…" picker |
| Slide-in drawer / animated sheet | Transition frames + large dirty region | Full-page menu or fixed sidebar |
| Live search suggestions | Repaint on every keystroke | Explicit Search button; results on a new page |
| Ripple / transition / fade | Each frame a waveform cycle | Instant state change; DU inversion of the control |
| Drop shadows, glassmorphism, transparency | Grey mush; forces grey waveforms | Solid 1–2 px borders, white fills |
| Colour-only status (red/green) | Invisible on mono, weak on Kaleido | Text + icon shape + position; colour only as redundant tint |
| Light-grey hairline separators | Disappear or dither | Solid black rules or whitespace |
| Floating action button over content | Overlap, obscures content | Button in fixed toolbar |
| Video / animated GIF backgrounds | Impossible to render cleanly | Static poster image, "Play" opens a dedicated mode |
| Dark theme following the OS | Large dark fills ghost and flash | Light default; optional 1-bit inverted mode with its own refresh cadence |

## 5. Stylus and handwriting UIs

- **Low-latency inking bypasses the normal UI pipeline.** On BOOX, `onyxsdk-pen`'s `TouchHelper` draws strokes directly in firmware: `TouchHelper.create(view, callback).setStrokeWidth(3.0f).setLimitRect(limit, exclude).openRawDrawing()`. Then `setRawDrawingEnabled(true)` starts scribbling and `false` pauses it. `setRawDrawingRenderEnabled(false)` disables firmware rendering, and `closeRawDrawing()` releases resources and "unlock[s] the screen." Critically, while raw drawing is enabled, "**the screen will not refresh**" (Onyx Pen SDK docs).\[42\]
- **Callbacks:** `onBeginRawDrawing → onRawDrawingTouchPointMoveReceived → onRawDrawingTouchPointListReceived → onEndRawDrawing`, plus parallel `…RawErasing…` callbacks for the stylus eraser button. `setStrokeStyle(TouchHelper.STROKE_STYLE_FOUNTAIN | STROKE_STYLE_PENCIL)` sets the stroke style, and `BrushRender.drawStroke(...)` with `EpdController.getMaxTouchPressure()` handles pressure.\[42\]
- **Implications for UI chrome:** exclude toolbars and palm zones from the ink area using `setLimitRect(limit, excludeRects)`. **Pause raw drawing whenever a popup or menu opens** and resume only when it closes. Open-source BOOX note apps (Notable, Notate) found that pans, ruler drags and surface recreation silently re-enabled raw drawing, so ink landed under popups. Their fix was a single "ink gate" owner for every raw-drawing switch.\[43\]\[44\] After pen-up, re-render the canvas through the normal pipeline once the stroke is committed. Community mods pause TouchHelper after ~2 s of no activity to refresh.\[45\]
- **Patterns:** fixed toolbar outside the ink rect; explicit pen/eraser/lasso tool states shown by inverted icons; undo/redo as buttons, not gestures that need animation; lasso moves committed on release, then a clean refresh (Supernote improved its lasso refresh in firmware 3.24.38).\[22\] Plugin puzzle generators such as the Supernote Sudoku plugin render grids natively as sharp bitmaps with solid backgrounds for pen-filled use.\[34\]
- **Supernote:** third-party APKs get **no public low-latency pen or refresh API**.\[23\] The official route is the plugin system, which builds React Native 0.79.2 projects from `@supernote-plugin/sn-plugin-template`, calls `PluginManager.init()`, and packages to `.snplg`.\[46\]\[47\] Ratta itself has warned that `PluginFileAPI.getElements` can fail with "Error 206" on broad scans.\[48\]

## 6. Platform implementation

### 6a. Web / CSS

**What the media queries mean.** The W3C Media Queries Level 4 spec (§5.4) defines `update: slow` as output that "is not able to render or display changes quickly enough for them to be perceived as a smooth animation. Example: E-ink screens or severely under-powered devices." `monochrome` reports bits per pixel in a monochrome frame buffer. **But real-device support is unreliable.** One developer notes "few e-ink browsers report" `update: slow`,\[49\] and another found **PocketBook reports a fast screen**, so they fell back to user-agent sniffing (PocketBook, Kindle, Kobo, Tolino).\[33\] Anti-fingerprinting shims may also force `update: fast`.\[50\] The older Kindle "Experimental Browser" on Paperwhite 1–4 is WebKit ~531, with **no custom properties, no flex/grid and no cascade layers**. Newer Kindles (Chromium, firmware 5.16.x and later) render modern CSS.\[26\] **Rule:** use the media queries as a hint, add a user-visible "E-ink mode" toggle that persists, and ship a plain-CSS fallback that needs no variables or flex.

```css
/* E-ink baseline: apply via media query OR an explicit html[data-eink] toggle */
@media (update: slow), (monochrome) { :root { --eink: 1; } }

html[data-eink], 
@media (update: slow), (monochrome) {} /* (illustrative: duplicate rules below under both selectors) */

html[data-eink] *, html[data-eink] *::before, html[data-eink] *::after {
  animation: none !important;
  transition: none !important;
  scroll-behavior: auto !important;
  box-shadow: none !important;
  text-shadow: none !important;
  filter: none !important;
  backdrop-filter: none !important;
  background-image: none !important;   /* kills gradients */
}
html[data-eink] {
  --ink-fg: #000; --ink-bg: #fff;
  --ink-border: 2px solid var(--ink-fg);
  --ink-border-strong: 3px solid var(--ink-fg);
  color: var(--ink-fg); background: var(--ink-bg);
  color-scheme: light;                  /* don't follow OS dark mode */
}
html[data-eink] body { font-size: 18px; line-height: 1.5; }
html[data-eink] main { max-width: 66ch; text-align: left; }
html[data-eink] hr, html[data-eink] .divider { border: 0; border-top: var(--ink-border); }
html[data-eink] button, html[data-eink] a.button, html[data-eink] input {
  min-height: 48px; min-width: 48px; border: var(--ink-border); background: #fff; color: #000;
}
html[data-eink] button:active { background: #000; color: #fff; } /* 1-bit inversion = DU-friendly */
html[data-eink] :focus-visible { outline: 3px solid #000; outline-offset: 2px; }
html[data-eink] [aria-selected="true"] { border-bottom: var(--ink-border-strong); }
html[data-eink] [aria-checked="true"]::before { content: "■ "; }
html[data-eink] .num { font-variant-numeric: tabular-nums; display: inline-block; min-width: 4ch; }
html[data-eink] .clock { -webkit-font-smoothing: none; font-smooth: never; } /* best-effort; ignored by many engines */
```

```js
// Opt-in detection: media hint first, persisted user choice always wins
const saved = localStorage.getItem('eink');
const hint = matchMedia('(update: slow), (monochrome)').matches
  || /Kindle|Kobo|PocketBook|Tolino/i.test(navigator.userAgent);
if (saved === '1' || (saved === null && hint)) document.documentElement.dataset.eink = '';
// Patch, don't re-render: touch only the changed text node
const patchText = (node, next) => { if (node.textContent !== next) node.textContent = next; };
```

Notes: `font-smooth: never` and `-webkit-font-smoothing: none` are non-standard and mostly macOS/WebKit. Treat them as best-effort; the dependable route to un-anti-aliased text is server-side rendering. `prefers-reduced-motion`, `prefers-contrast`, `hover: none` and `pointer: coarse` are worth honouring too. I found no evidence that e-ink browsers set `prefers-reduced-motion` automatically. The epaper-components.dev library (MIT, 81 components) resets `transition`/`animation` inside `.ink-page`, ships no `:hover` rules, patches DOM via `patchText`/`patchAttr`/`patchBoolAttr`, and runs a CI "refresh budget" test using a `MutationObserver` dirty-rectangle probe.\[1\]\[13\]

### 6b. Android on e-ink (Onyx BOOX and others)

Onyx SDK facts:
- Dependencies are `onyxsdk-base`, `onyxsdk-pen` and `onyxsdk-device`, hosted on Onyx's own Maven repository, not Maven Central.\[51\]
- Onyx says `EpdController`'s screen-update API "is rather primitive"; apps should use `EpdDeviceManager` as a wrapper.\[52\] The changelog notes 1.2.3 added EpdDeviceManager and recommends `com.onyx.android.sdk.api` as the more stable surface.\[53\]
- `EpdController.setWebViewContrastOptimize(WebView, boolean)` keeps a WebView out of A2 mode.\[52\]

Calls seen in demos and forums (a subset is officially documented):

```java
// Text page: reduced-flash 16-grey page turns
EpdController.setViewDefaultUpdateMode(readerView, UpdateMode.REGAL);
// Fast 1-bit feedback for a small control
EpdController.invalidate(button, UpdateMode.DU);
// Clearing refresh (e.g. on chapter change, after scrolling stops, after dismissing a dialog)
EpdController.invalidate(readerView, UpdateMode.GC);
EpdController.repaintEveryThing(UpdateMode.GC);           // full-screen GC repaint (demo code)
// Automatic GC every N partial updates (Onyx demo uses 5)
EpdDeviceManager.setGcInterval(5);
EpdDeviceManager.applyWithGCIntervalWithoutRegal(textView);
EpdDeviceManager.applyGCUpdate(view);                     // forum usage
// Temporary fast mode for scrolling/dragging, then leave it and clean up
EpdDeviceManager.enterAnimationUpdate(true);
// ... scroll ...
EpdDeviceManager.exitAnimationUpdate(true);               // name per forum/autodocs; verify against your SDK
EpdController.invalidate(listView, UpdateMode.GC);
// Root-view post optimisation (argument meaning undocumented)
EpdController.enablePost(rootView, 1);
// App-scope mode (newer SDK)
Device.currentDevice().setAppScopeRefreshMode(UpdateOption.FAST_X);
```

Caveats:
- The repo's own issues report "Files referenced from the readme are 404" (#97), "enterAnimationUpdate doesn't work on poke 4 light" (#103), and "Can't prevent automatic screen updates via EpdDeviceManager" (#89).\[54\]
- The legacy SDK warns that `postInvalidate` with GC "does not take effect immediately."\[55\]
- Newer Qualcomm-based BOOX devices use a different controller path (KOReader PR #250).\[19\]\[56\]
- Users can override any app's mode in the BOOX E-Ink Center, so your app's requests may be superseded.\[27\]\[51\]\[57\]

Recommended policy: Regal or HD for reading views. DU for control feedback. A fast mode only during active scroll or drag, then a GC. `setGcInterval` around 5–10 for list UIs.

General Android tips (my synthesis, consistent with the sources): set `android:overScrollMode="never"`; disable ripples (EinkBro removes "button press visual feedback")\[58\] or replace them with a state-list that inverts the control; turn off window, activity and fragment transitions and `ItemAnimator` (`recyclerView.itemAnimator = null`); in Compose, use `indication = null` with your own pressed-state inversion and avoid `animate*AsState`; page RecyclerViews with explicit page-down that scrolls by one viewport height. **Detecting e-ink** has no Android standard. Check `Build.MANUFACTURER`/`BRAND` (e.g. "ONYX") or the presence of Onyx SDK classes, and always offer a manual toggle.

**Supernote Nomad / Manta (Chauvet OS, Android 11, no GMS).**\[59\]\[60\] The Nomad (A6 X2) has a 7.8" panel at 1404×1872 and 300 PPI, an RK3566 with 4 GB RAM, a Wacom EMR stylus, and sidebar buttons exposed as the "ratta-slide" input device (key codes 310/301).\[23\]\[59\] Sideloading is in Settings → Security & Privacy → Sideloading (added in Chauvet 3.16.27).\[22\] There is no public third-party refresh API, and the only documented full refresh is the sidebar swipe.\[23\] Third-party apps therefore have to manage ghosting through design alone. One open-source reader app simply forces "full-screen e-ink refresh every 8 page turns" using its own redraw strategy.\[59\] Android Doze also suspends networking when idle, which matters for live dashboards.\[23\]

**Reference apps:** KOReader (mainly black-and-white UI "because gradients and different shades of gray can cause flashing and ghosting"; configurable "Full refresh rate": never, every page, every 6 pages, every chapter, custom, with separate night-mode rates; "Always flash on pages with images"; flashing of buttons and menu items toggleable).\[28\]\[61\]\[62\] EinkBro (page-up/down toolbar buttons, volume keys, edge-tap zones, no animations, high-contrast icons, reader mode, EPUB export).\[35\]\[40\]

### 6c. Embedded e-paper

- **Vendor limits (Waveshare):** do not use partial refresh continuously, and do a full refresh "after several partial refreshes" (5 rounds on some panels; "typically every 5–10 updates or … once per hour" in the ESP32 tutorial). Keep a refresh interval of **at least 180 s** for panels without partial support, refresh **at least once every 24 h**, and clear the screen before long storage. Add the full-refresh init function when switching from partial back to full. Avoid direct sunlight and UV.\[6\]\[7\]\[15\]\[63\]\[64\]
- **Example timings (Waveshare 7.5" V2, 800×480, 4 greys):** full 4 s, fast 1.5 s, partial 0.4 s, 4-grey 2.1 s.\[65\]
- **GxEPD2 constraints:** partial windows align to byte boundaries (x and width rounded to multiples of 8 in the physical x direction). Check `display.epd2.hasFastPartialUpdate`. 6/7-colour panels have no partial refresh.\[66\]\[67\]

```cpp
// GxEPD2 pattern: full frame once, then small partial windows, periodic full refresh
const uint8_t FULL_EVERY = 10; uint8_t partials = 0;
void drawFull() {
  display.setFullWindow(); display.firstPage();
  do { display.fillScreen(GxEPD_WHITE); drawStaticLayout(); drawValues(); } while (display.nextPage());
  partials = 0;
}
void updateValue() {
  if (!display.epd2.hasFastPartialUpdate || ++partials >= FULL_EVERY) { drawFull(); return; }
  display.setPartialWindow(VAL_X, VAL_Y, VAL_W, VAL_H);  // x/w multiples of 8; keep it small and 1-bit
  display.firstPage();
  do { display.fillScreen(GxEPD_WHITE); drawValues(); } while (display.nextPage());
  display.hibernate();                                   // panel holds the image with no power
}
```

**Deep-sleep dashboard layout:** put static chrome (labels, borders) in a full refresh, and volatile values in one grouped, fixed-size, black-and-white block that can take a partial window. Show a "last updated HH:MM" stamp, because the image persists even if the device dies, so stale data must be self-evidently stale.

### 6d. Server-rendered dashboards (TRMNL, Home Assistant, Kindle dashboards)

- **TRMNL OG:** 800×480, 1-bit or 2-bit (4 greys). Its framework adapts the same markup to other bit depths and palettes (`screen--1bit`, `screen--2bit`, `screen--4bit`, colour palettes). Greys dither on limited palettes. Layouts are full, half-horizontal, half-vertical and quadrant. BYOS images must be exactly 800×480 at 1 bpp for BMP.\[29\]\[31\]\[68\]\[69\]
- **Pipeline:** render HTML at native resolution, screenshot, convert to 1-bit, then verify the output.\[38\]

```bash
npx playwright screenshot template.html raw.png --viewport-size=800,480
magick raw.png -monochrome -colors 2 -depth 1 -strip png:output.png   # thresholds+dithers to 1-bit
magick identify -verbose output.png | grep -E "(Geometry|Depth|Colors|Type)"  # expect 800x480, 1-bit, Bilevel
```

Use bold fonts at 14 px or more and avoid gradients and anti-aliasing.\[38\] For photos, contrast-stretch and Floyd–Steinberg dither, but render text unanti-aliased (bitmap or thresholded) so it stays crisp.\[36\] Keep 16-grey output for 4-bit panels rather than forcing 1-bit.

### Device-class reference

| Class | Typical size | Resolution / PPI | Greys / colours | Typical refresh | Input |
|---|---|---|---|---|---|
| Mono e-reader (Kindle, Kobo, BOOX Go 6/7) | 6–7" | ~1072×1448–1264×1680; 300 PPI (older 212 PPI) | 16 greys | Page turn ~260–450 ms; full flash every N pages | Capacitive touch, page buttons on some |
| Mono e-note (Supernote Nomad/Manta, reMarkable 2, BOOX Go 10.3) | 7.8–10.3" | Nomad 1404×1872 @ 300 PPI | 16 greys | DU/Regal for UI; firmware pen path much faster | EMR/active stylus + touch; sidebar or physical buttons |
| Colour Kaleido 3 tablet (BOOX Note Air C, Kobo Libra Colour) | 6–13.3" | 300 PPI mono / 150 PPI colour | 16 greys + 4,096 colours | Mono like Carta; colour slower | Touch, stylus on note models |
| Colour Gallery 3 tablet (reMarkable Paper Pro) | 11.8" | 2160×1620 @ 229 PPI | ~20,000 (device) | 350 ms mono to 1.5 s best colour; colour flashes | Stylus + touch |
| E-ink phone / pocket (BOOX Palma, Hisense A-series, Mudita) | ~6" | Varies (not verified here) | 16 greys (mono models) | Android modes as BOOX | Touch, hardware keys |
| Small embedded panel (Waveshare, Good Display, Inkplate, TRMNL) | 1.5–7.5" | e.g. 800×480 (~125 PPI at 7.5") | 1-bit, 4 greys, or B/W/R | Full ~1.5–4 s, partial ~0.3–0.4 s; ≥180 s interval advised without partial | Buttons, none, or server push |
| Large colour signage (Spectra 6) | 13.3–31.5" | 1600×1200 (13.3"); 2560×1440 @ 94 PPI (31.5"); up to 200 PPI | 6 native colours (+dither) | ~12–35 s full, no partial | None (scheduled/server) |

Daylight-style **reflective LCDs** are not electrophoretic. They refresh at LCD rates without ghosting, so motion is less of a problem, but low-colour reflective contrast rules still apply. Do not apply waveform rules to them. This comparison is my inference, not sourced detail.

## 7. Accessibility

- Contrast falls in dim light and varies by device and frontlight. Pure black on white is the only reliably safe pairing. Devices without frontlights (e.g. Supernote Nomad) depend entirely on ambient light.
- Colour-independent state is structural on e-ink. It satisfies WCAG 1.4.1 (colour not the only means) by default.\[13\]
- Support text scaling. EinkBro exposes font-size and bold toggles, and BOOX offers per-app contrast and "darkening" to thicken faint text.\[40\]\[57\] Ensure layouts reflow to large text without overlapping or overflowing the viewport.
- Text-first status ("Failed — retry in 30 s") is also what screen readers announce.\[13\]

## 8. Testing and simulation

- **Simulate cheaply:** convert screenshots to 16-grey and 1-bit (ImageMagick `-colorspace Gray -colors 16` and `-monochrome`). Disable animations in DevTools. Emulate `update: slow` and `monochrome` where the browser supports it (Chrome's rendering emulation covers `prefers-*`; support for `update`/`monochrome` emulation varies, so verify). Use TRMNL's "Render Image" preview for exact bitmaps.\[68\]
- **Measure the dirty rectangle:** use a `MutationObserver` union-of-bounding-boxes probe as a CI budget (epaper-components.dev).\[1\]
- **What only real hardware shows:** ghost accumulation and when to clear it, tap latency, flash annoyance, colour shift on Kaleido and Gallery, cold-temperature behaviour, frontlight-off legibility, and whether the vendor's per-app mode overrides yours. withintent.com: "test your ideas on an actual e-ink device."\[12\]

### Design-review checklist

1. No hover-only information; no animation, transition, ripple, spinner or shimmer.
2. Every state is readable as text (plus shape or position); colour is only redundant.
3. Pure black on white for all readable content; greys only in large static areas; no shadows, gradients or transparency.
4. Body text at least 16–18 px (web) or 14 sp (Android); no hairline weights; 60–75 characters per line; left-aligned.
5. Touch targets at least 48 px/dp (36 dp in the centre is the Onyx minimum); edge controls at least 48 dp.
6. Tap feedback is a local 1-bit inversion; input is debounced.
7. Pagination with "Page X of Y", page keys and edge taps; no infinite scroll, carousels or drag-and-drop.
8. Volatile values are grouped, B/W, in fixed-width tabular-nums slots; updates are batched.
9. Defined refresh policy: fast mode for interaction, clearing refresh every N updates and after scroll, menus or image pages; separate cadence for inverted mode.
10. Persistent toolbar or navigation; menus as full pages or fixed panels; no FABs or overlays covering content.
11. Explicit-submit search and minimal keyboard use.
12. Useful sleep/lock screen and stale-data timestamps.
13. Colour panels: designed mono first, palette limited to native inks, no colour text at 150 PPI.
14. Pen apps: ink area excludes chrome, raw drawing is paused under every popup, clean refresh after commit.
15. Verified on a real device in dim light, with frontlight off, and after 20+ page turns without a full refresh.

## Caveats

- **Vendor-specific:** all `EpdController`/`EpdDeviceManager`/`TouchHelper` APIs are Onyx-only and change between SDK versions and SoCs. Several method names (`exitAnimationUpdate`, `applyGCOnce`, `enablePost` arguments) come from demos, forums or auto-generated docs, not from Onyx's own `EPD-Update-Mode.md`, which I could not retrieve verbatim. Verify against the SDK version you ship.
- **Timings are reference values.** E Ink's are at 25 °C and 85 Hz. Device firmware, panel lot, size and temperature change them, and some QC guides cite GC16 at 700–1,200 ms on real devices.\[70\]
- **Disputed:** serif vs sans for body text; GC16 flash description in secondary sources; Kaleido 3 colour refresh times (secondary sources only); Gallery 3 colour count (50,000 for ACeP vs 20,000 on Paper Pro per reMarkable); full-refresh cadence (5 to 50 partials, so tune by eye).
- **Unverified or community-reported:** Supernote sideloading and ADB behaviour across firmware, Paper Pro ghosting on early batches, Kindle/Kobo mode mappings, and real-world `update: slow` reporting by e-reader browsers.\[23\]\[24\]
- **Missing primary guidance:** I found no official UI design guidelines from E Ink, Ratta, reMarkable, Amazon, Kobo or PocketBook. The Onyx guide is six short rules. The rest of this rulebook is a synthesis of engineering docs and practitioner sources.

## Sources

1. [How E-Paper Partial Refresh Works — Waveforms, Ghosting and the Damaged Rectangle](https://epaper-components.dev/guides/partial-refresh/)
2. [IT8951/docs/enums/\_it8951\_.waveform.md at master · gnzzz/IT8951 · GitHub](https://github.com/gnzzz/IT8951/blob/master/docs/enums/_it8951_.waveform.md)
3. [13.3˝ ePaper Display (VB3300-NCB) Table of Contents Firmware Update SOP](<https://shopkits.eink.com/en/download/0223011714bb676200/User%20Manual%20-%2013.3''ePaper%20Display%20(VB3300-NCB).pdf>)
4. [13.3˝ ePaper Display (VB3300-NCB)](<https://www.eink-shopkits.wdd.idv.tw/en/download/0223011714bb676200/User%20Manual%20-%2013.3''ePaper%20Display%20(VB3300-NCB).pdf>)
5. [5inch\_e-Paper FAQ](https://docs.waveshare.com/5inch_e-Paper/FAQ)
6. [1.54inch e-Paper Module Manual - Waveshare Wiki](https://www.waveshare.com/wiki/1.54inch_e-Paper_Module_Manual)
7. [ESP32 E-Paper Tutorial: Electrophoretic Display Principles and Full/Partial Refresh Driving](https://docs.waveshare.com/ESP32-Peripheral-Tutorials/Display/E-Paper)
8. [E-Ink Tablet Series (with stylus ) Universal User Manual V4.0 Onyx](https://ebookreader.dk/images/upload/Onyx%20BOOX%20Go%2010%203%20User%20Manual.pdf)
9. [Onyx Android Demo (onyx-intl/onyxandroiddemo)](https://context7.com/onyx-intl/onyxandroiddemo)
10. [OnyxAndroidDemo/doc/Eink-Develop-Guide.md at master · onyx-intl/OnyxAndroidDemo](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/Eink-Develop-Guide.md)
11. [Introduction - Supernote](https://docs.supernote.com/en)
12. [How to Design for E-Ink Devices](https://www.withintent.com/blog/e-ink-design/)
13. [Designing Interfaces for E-Ink — Contrast, Typography and Life Without Hover](https://epaper-components.dev/guides/designing-for-eink/)
14. [E Ink Gallery 3 and Spectra 6: Full-Color E Paper](https://thebestereader.com/technology/e-ink-gallery/)
15. [1.64inch e-Paper Module (G) Manual - Waveshare Wiki](<https://www.waveshare.com/wiki/1.64inch_e-Paper_Module_(G)_Manual>)
16. [How E Ink Displays Mimic Real Paper: Physics, Waveforms, and Firmware](https://tech-champion.com/hardware/how-e-ink-displays-mimic-real-paper-physics-waveforms-and-firmware/)
17. [E-Paper Waveform Modes Glossary: What A2, DU4 and GC16 Actually Mean](https://inkframe.net/en/guides/e-paper-waveform-modes-glossary)
18. [Inkplate 13SPECTRA - Features of E-Ink's Spectra 6 Panel & Tales From Our Time at LOPEC 2026](https://www.crowdsupply.com/soldered/inkplate-13spectra/updates/features-of-e-inks-spectra-6-panel-and-tales-from-our-time-at-lopec-2026)
19. [Implement EPD Controller for newer Onyx Boox devices (Qualcomm) by Galunid · Pull Request #250 · koreader/android-luajit-launcher · GitHub](https://github.com/koreader/android-luajit-launcher/pull/250)
20. [eBook Reader Series (without stylus ) Universal User Manual V3.5.3 Onyx](https://ebookreader.dk/images/upload/Onyx%20BOOX%20Go%20Color%207%20Gen%20II%20User%20Manual.pdf)
21. [Reduce E-Ink Ghosting and Refresh Flicker: Settings and Fixes](https://www.itechguides.com/e-ink-ghosting-and-black-flashes-how-to-reduce-both-without-damaging-the-screen/)
22. [Supernote Manta & Nomad Changelog - Supernote](https://support.supernote.com/change-log/changelog-for-manta-and-nomad)
23. [tt TUI on the Supernote Nomad (map) · Issue #1 · vieitesss/tt · GitHub](https://github.com/vieitesss/tt/issues/1)
24. [GitHub - pfjarschel/remarkable-paperpro-ghostbuster-reloaded: A brute force workaround for faulty Remarkable Paper Pro screens. · GitHub](https://github.com/pfjarschel/remarkable-paperpro-ghostbuster-reloaded)
25. [The E-Ink Dilemma: Why the reMarkable Pure’s Black-and-White Simplicity Beats the Paper Pro’s Color Ambition](https://www.svartling.net/2026/05/the-e-ink-dilemma-why-remarkable-pures.html)
26. [Make the site readable on Kindle and other e-ink browsers by r-cha · Pull Request #9 · r-cha/r-cha · GitHub](https://github.com/r-cha/r-cha/pull/9)
27. [Boox Note Air 4 C Review: The Android E-Ink Tablet](https://notetechhub.com/boox-note-air-4-c-review-the-android-e-ink-tablet-that-does-almost-everything/)
28. [KOReader User Guide](https://koreader.rocks/user_guide/)
29. [Trmnl](https://trmnl.com/framework/docs/3.4/color_palettes.md)
30. [Beyond 6 colors: exploring dithering on Spectra 6-color e-ink displays « Adafruit Industries](https://blog.adafruit.com/2026/01/05/beyond-6-colors-exploring-dithering-on-spectra-6-color-e-ink-displays/)
31. [Screen Templating](https://docs.trmnl.com/go/private-plugins/templates)
32. [V3.4 Enhancement Guide · TRMNL Framework](https://trmnl.com/framework/docs/3.4/v3_enhancement_guide)
33. [No animations on e-book readers by thorsten-klein · Pull Request #32 · thorsten-klein/logic-puzzles · GitHub](https://github.com/thorsten-klein/logic-puzzles/pull/32)
34. [GitHub - wolfsolver/supernote-sudoku-plugin: Sudoku Generator for Ratta Supernote](https://github.com/wolfsolver/supernote-sudoku-plugin)
35. [GitHub - lkant8/browser: An Android web browser based on webview, which is specialized for E-Ink device. · GitHub](https://github.com/lkant8/browser)
36. [BOO-73: E-ink display plugin (TRMNL) by chorsnell · Pull Request #99 · chorsnell/moonreader-dashboard · GitHub](https://github.com/chorsnell/moonreader-dashboard/pull/99)
37. [How to Set Up KOReader on a Boox Tablet](https://futurion.blog/how-to-set-up-koreader-on-a-boox-tablet-page-buttons-refresh-fonts-and-progress-sync/)
38. [TRMNL e-ink display image generator skill for Claude Code · GitHub](https://gist.github.com/kieranklaassen/ea63f29e62a4634c0b8533a459b9cc69)
39. [trmnl - OpenClaw Skill](https://moltbotden.com/skills/trmnl)
40. [EinkBro APK for Android Download](https://m.apkpure.com/einkbro-fast-light-browser/info.plateaukao.einkbro)
41. [GitHub - balcsida/supernote-nomad-no-sleep-refresh: Magisk module for the Supernote Nomad (A6 X2): no full-screen e-ink refresh when going to sleep or waking with Sleep Screen set to Last Viewed Page · GitHub](https://github.com/balcsida/supernote-nomad-no-sleep-refresh)
42. <https://raw.githubusercontent.com/onyx-intl/OnyxAndroidDemo/master/doc/Onyx-Pen-SDK.md>
43. [Give raw drawing one owner: RawDrawingController by Ethran · Pull Request #394 · Ethran/notable · GitHub](https://github.com/Ethran/notable/pull/394)
44. [Keep the stylus from inking under the pen settings popup by 0x696c757a696f · Pull Request #20 · 0x696c757a696f/notate · GitHub](https://github.com/0x696c757a696f/notate/pull/20)
45. [\[Feature Request / Pipe Dream\] No Pen Lag for 3rd Party Note Apps - Note Series - BOOX](http://bbs.onyx-international.com/t/feature-request-pipe-dream-no-pen-lag-for-3rd-party-note-apps/1942/10)
46. [GitHub - ofples/supernote-plugin-research: Supernote plugin SDK research and plugin development (TaskHarvest, SmartGestures, NotesBridge) · GitHub](https://github.com/ofples/supernote-plugin-research)
47. [Your First Plugin - Supernote](https://docs.supernote.com/en/first-plugin)
48. [GitHub - taoist22/sn-links · GitHub](https://github.com/taoist22/sn-links)
49. [Add an e-ink display mode to the reader · Issue #175 · orhunakkan/agentic-library · GitHub](https://github.com/orhunakkan/agentic-library/issues/175)
50. [Answer color-gamut/monochrome/update for a generic sRGB display (ETP-010) by theoden8 · Pull Request #1164 · theoden8/webspace\_app · GitHub](https://github.com/theoden8/webspace_app/pull/1164)
51. [In e-ink mode, nothing clears the ghosts a page turn leaves · Issue #176 · rbioteau/patra · GitHub](https://github.com/rbioteau/patra/issues/176)
52. [OnyxAndroidDemo/doc/EpdController.md at master · onyx-intl/OnyxAndroidDemo · GitHub](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/EpdController.md)
53. [Githubusercontent](https://raw.githubusercontent.com/onyx-intl/OnyxAndroidDemo/master/doc/Onyx-Base-SDK.md)
54. [Issues · onyx-intl/OnyxAndroidDemo · GitHub](https://github.com/onyx-intl/OnyxAndroidDemo/issues)
55. [OnyxAndroidSDK/src/com/onyx/android/sdk/device/EpdController.java at master · androidli/OnyxAndroidSDK · GitHub](https://github.com/androidli/OnyxAndroidSDK/blob/master/src/com/onyx/android/sdk/device/EpdController.java)
56. [github.com](https://github.com/koreader/koreader-base/pull/1221)
57. [BOOX Refresh Modes Explained (and How to Set Them Per App)](https://www.tifan.ca/guides/boox-refresh-modes-explained)
58. [\[EInk Browser v8.0\] A new browser app for E-Ink devices - MobileRead Forums](https://www.mobileread.com/forums/showthread.php?p=4107190)
59. [GitHub - mihaiCroitoru/SupernoteReader · GitHub](https://github.com/mihaiCroitoru/SupernoteReader)
60. [Sideload apps onto a Supernote device](https://code.adonline.id.au/sideload-apps-onto-a-supernote-device/)
61. [KOReader Settings for Manga, Comics and CBZ Files](https://futurion.blog/koreader-settings-for-manga-and-comics-cbz-files-right-to-left-page-turns-and-contrast-on-e-ink/)
62. [0% found this document useful (0 votes)](https://www.scribd.com/document/595238502/koreader-user-guide)
63. [4inch e-Paper HAT+ (E) Manual - Waveshare Wiki](<https://www.waveshare.com/wiki/4inch_e-Paper_HAT+_(E)_Manual>)
64. [FAQ](https://docs.waveshare.com/1.54inch_e-Paper_E/FAQ)
65. [7.5inch e-Paper HAT Manual - Waveshare Wiki](https://www.waveshare.com/wiki/7.5inch_e-Paper_HAT_Manual)
66. [GxEPD2/examples/GxEPD2\_GFX\_Example/GxEPD2\_GFX\_Example.ino at master · ZinggJM/GxEPD2 · GitHub](https://github.com/ZinggJM/GxEPD2/blob/master/examples/GxEPD2_GFX_Example/GxEPD2_GFX_Example.ino)
67. [GDEP073E01 (Spectra 6 color E-Ink) - Partial update supported by GxEPD2? · ZinggJM/GxEPD2 · Discussion #161 · GitHub](https://github.com/ZinggJM/GxEPD2/discussions/161)
68. [Build an E-Ink Home Assistant Dashboard (TRMNL, E1001, Inkplate)](https://computingforgeeks.com/build-e-ink-dashboard/)
69. [GitHub - stiles/trmnl: Plugins, scripts and notes for a TRMNL e-ink display. · GitHub](https://github.com/stiles/trmnl)
70. [E-Reader E-Ink Ghosting & Page-Turn Latency QC Guide · TradeAider](https://www.tradeaiders.com/e-readers-e-ink-display-ghosting-artifact-benchmarking-and-page-turn-latency-standards.html)

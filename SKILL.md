---
name: eink-ui-design
description: Design, build, adapt and review user interfaces for e-ink / e-paper screens - e-readers and e-notes (Kindle, Kobo, BOOX, Supernote, reMarkable, PocketBook), ESP32/Arduino e-paper panels (Waveshare, GxEPD2, Inkplate), TRMNL and Home Assistant dashboards, colour e-paper (Kaleido, Gallery, Spectra) and signage. Use this skill whenever the target screen is e-ink, even if the user only names the device or describes a symptom - ghosting, flashing, smearing, slow refresh, grey text that vanishes, laggy menus, pen ink landing under a popup - and whether the work is CSS, Android/Compose, firmware, native Linux, an image pipeline, a mockup or a design review. Ordinary web and mobile habits (animation, hover, grey text, scrolling, spinners, toasts) actively break on these screens, so consult it before writing any UI code or layout for one. Not for LCD or OLED screens that merely have a paper-like theme.
---

# E-ink UI design

## The model everything follows from

An e-ink screen holds its image with no power, and **every change costs a waveform**: a timed voltage sequence that takes 0.1 s to 30 s depending on the panel. Three consequences decide almost every design question:

1. **Changes are the budget, not pixels or CPU.** A static screen is free. Animation is a queue of slow, dirty updates.
2. **The bounding box of what changed is the unit of cost.** Two small changes in opposite corners can cost a full-page update. One grey pixel inside the box rules out the fast black/white waveform for the whole box.
3. **Fast updates leave ghosts.** Only a clearing (flashing) refresh removes them, so somebody has to schedule one. If nobody owns that decision, the screen degrades until the user complains.

So: design pages, not feeds. Draw in black on white. Put state in words, shape and position. Keep what changes small, grouped and 1-bit. Clear on a schedule.

For a rule not covered here, ask: *how many updates does this cause, how big is the box, and does it need grey?*

## Workflow

1. **Identify the target**: panel (mono / colour, bit depth, PPI), input (touch, pen, buttons, none), and who controls refresh. If the user hasn't said and the code doesn't show it, assume a 300 PPI mono touch device, say so, and carry on.
2. **Read the reference for the platform** (only the one you need):

   | Target | Read |
   |---|---|
   | Web page or web app in an e-reader browser | `references/web.md`; start from `assets/eink.css` |
   | Android app: BOOX, Supernote, other; any pen app | `references/android.md` |
   | ESP32/Arduino panel, TRMNL, Home Assistant, rendered images | `references/embedded.md` |
   | You drive the panel yourself (Linux, custom driver), colour e-paper, or you need waveform timings or device specs | `references/display-tech.md` |

3. **Split the screen into static and volatile regions** before choosing any styling. This is the layout decision that matters most.
4. **Build or adapt** with the rules below. When adapting existing UI, keep its function: each removed pattern needs its replacement from the table, not just deletion.
5. **Set the refresh policy** (see below) and tell the user what it is.
6. **Check it**: run the checklist, and render to 1-bit or 16 greys and look at the image when you can.

Numbers here are sensible defaults to tune on the device, not laws. Panel, firmware and temperature all shift them, so say that when you quote one.

## Visual rules

- **Pure black on pure white for anything that must be read.** Grey text and thin grey lines dither or vanish, especially in dim light, and many devices have no frontlight.
- **Grey only for large, static, decorative areas**, never as the only difference between two states. Greys are not perceptually even; neighbours merge.
- **Solid borders**, 2 px for normal, 3 px or more for emphasis. No shadows, gradients, blur or transparency: they turn to stains and force the slow grey waveform.
- **Distinguish categories by pattern**: hatching, double borders, solid blocks, labels. If it would survive a photocopier, it works.
- **Disabled controls** keep black text and change shape instead: dashed border, or a word saying why.
- **Icons**: filled or heavy-outline, always labelled where the meaning isn't obvious. No hairlines.
- **Type**: body at least 16-18 px (web; more in old readers that report physical pixels, see `references/web.md`), 14 sp (Android), 14 px bold (small 1-bit panels). No light weights. Sturdy serif is fine for long reading at about 300 PPI; use a heavier sans for UI labels, low PPI and 1-bit. Left-align, 60-75 characters per line.
- **Images**: photos get contrast-stretched, then dithered. Text never gets dithered.
- **Dark mode**: default to light and don't follow the OS theme, because large black areas ghost badly. If offered, make it an explicit setting, purely 1-bit, with its own more frequent clearing refresh.
- **Colour**: design in mono first, then add colour only to repeat what a label already says. No coloured text or thin lines.

## Interaction rules

- **Tap feedback**: invert the pressed control only, instantly. Users wait 150-300 ms for any response, so without this they tap again. Debounce, so repeats don't queue updates.
- **Pressed and selected must look different.** Inversion means "pressed". Show the lasting state (current tool, active tab, ticked item) another way: a thick bar, a filled mark, a double border. If both invert, a tap on the current item shows nothing and a finished tap looks stuck.
- **Never repaint on hover.** Fingers have none, so hover-only information is lost. Active pens (Wacom EMR and similar) *do* hover, and a highlight or cursor that follows the pen smears the page.
- **Touch targets** at least 48 px/dp, spaced so a miss doesn't hit a neighbour.
- **Paginate.** "Page 3 of 12", previous/next controls, edge-tap zones, and hardware page keys where they exist. If scrolling is unavoidable, jump by a whole page.
- **Fixed chrome.** Toolbars and navigation stay in one place at one size. Menus are full pages or fixed panels.
- **Volatile numbers** sit in fixed-width slots with tabular digits, so 9 → 10 doesn't reflow the row.
- **Batch on a clock, not on an event.** Four data sources arriving separately should cause one paint. Stay under about 4 updates per second even in fast modes.
- **Text entry is expensive.** Prefer pickers, presets and handwriting. Submit explicitly.
- **The screen outlives the software.** The last image stays when the device sleeps or dies, so put something useful there. A dead device can't mark its own data as old, so live data carries both times from the start: "Updated 14:05, old after 14:20".

### Replace, don't just remove

| Instead of | Use |
|---|---|
| Spinner, indeterminate bar, shimmer | Static "Loading…", or steps: "3 of 8" |
| Infinite or momentum scroll | Pages with "Page X of Y" |
| Carousel | Paged list with previous/next |
| Hover tooltip, hover-revealed actions | Visible labels and actions |
| Auto-dismissing toast (two updates, easily missed) | A status line that stays until the next action |
| Drag to reorder | Move up / Move down, or "Move to…" |
| Slide-in drawer, animated sheet | Full-page menu or fixed panel |
| Search as you type | Search button, results on a page |
| Ripple, fade, transition | Instant inversion |
| Red/green status | Word plus shape: "■ Failed, retry in 30 s" |
| Floating button over content | Button in the fixed toolbar |
| Autoplaying video, GIF | Still image with an explicit Play |

## Refresh policy

Decide these for every design, and write them where the next developer will find them:

- **Interaction** (press states, toggles, typing): fast 1-bit mode, smallest possible box.
- **Reading and page turns**: reduced-flash 16-grey mode.
- **Clearing**: after every N fast updates, and after events that leave heavy ghosts (closing a menu or dialog, end of a scroll, leaving an image page). Start N at 5-10 for UI and small panels, and tune by eye. Let the user change it if you can: flash tolerance is personal.
- **Never** fast-update indefinitely. Some panel makers warn of permanent damage.

Check what the platform really lets you control. A web page and a Supernote app have **no public refresh API**. Say so plainly and manage ghosting by design (fewer, smaller changes; new pages instead of overlays) rather than inventing a call.

## Checklist

Use it on your own work before finishing, and as the frame for reviews.

1. Nothing moves, fades or spins. Nothing repaints on hover.
2. Every state is readable with colour and grey removed.
3. Readable content is black on white. No shadows, gradients or transparency.
4. Type is large and heavy enough. Targets are at least 48 px/dp.
5. Pressing something inverts only that thing, looks different from "selected", and input is debounced.
6. Long content is paged, with its position shown.
7. Volatile values are grouped, 1-bit, in fixed slots, and painted together.
8. Someone owns the clearing refresh, or its absence is stated.
9. Live data carries its time and says when it is out of date.
10. Pen apps: chrome is outside the ink area, and ink is paused under every popup.

**Reviews**: order findings by what the user of the device will notice first. For each, give the place in the code or screen, what happens on the panel, and the concrete replacement.

**Finish by naming what only hardware can show**: ghost build-up after 20 or more page turns, flash annoyance, tap latency, dim-light legibility, colour shift, cold behaviour. A screenshot on an LCD proves none of these, so don't claim it does.

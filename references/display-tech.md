# Display technology: waveforms, colour, devices

Contents: Waveforms · Driving the panel yourself · Colour · Device classes · What is uncertain

## Waveforms

E Ink reference figures at 25 °C and 85 Hz. Real devices are often slower, and cold makes everything slower and ghostier.

| Mode | Greys | Time | Flash and ghosts | Use |
|---|---|---|---|---|
| INIT | clears to white | ~2 s | flashes repeatedly | power-on or unknown state only |
| GC16 | 16 | 450 ms (reports up to 1.2 s) | flashes, clears ghosts | clearing, images |
| GL16 | 16 | 450 ms | little flash, slight residue | anti-aliased text on white |
| GLR16 / GLD16 (Regal) | 16 | ~450 ms | little flash, fewer artefacts | page turns |
| DU | black/white result | 260 ms | no flash, some residue | press states, menus, pen |
| DU4 | 4 | ~290 ms | no flash, moderate ghosts | 4-grey menus |
| A2 | black/white only | 120 ms | no flash, ghosts build up | scroll, drag, crude motion |

GL16 is not faster than GC16; it only flashes less.

## Driving the panel yourself

For custom drivers, compositors or native Linux apps:

| UI event | Mode | Box |
|---|---|---|
| Pen stroke | DU or A2, or the driver's own pen path | the new segment only |
| Pen hover, pointer move | **no update** | - |
| Press, toggle, cursor, typing | DU | the control |
| Menu or dialog opens | DU if 1-bit, else GL16 | the panel |
| Menu or dialog closes | GL16 | what it covered |
| Page turn | Regal or GL16 | page |
| Image page | GC16 | page |
| Nth fast update, or idle after many | GC16 | screen |

- Leave A2 cleanly: its region must be pure black and white before entering and after leaving, or greys go wrong.
- Merge damage within a short window, but don't merge distant small boxes into one huge one if the controller can run regions independently.
- Do the clearing refresh when the user is idle or already expects a change (page turn), not in the middle of a stroke or tap.
- Measure rather than eyeball: log mode, box and count for each update. Hovering for ten seconds should log zero.

## Colour

| Type | Found in | Resolution | Refresh | So |
|---|---|---|---|---|
| Kaleido 3 (filter over mono) | BOOX C models, Kobo Colour | 300 PPI mono, **150 PPI colour**, 4,096 muted colours | mono as usual, colour slower | darker page; no coloured text or fine lines |
| Gallery 3 (pigments) | reMarkable Paper Pro | 229 PPI there, ~20,000 colours | 350 ms mono, 0.5-1.5 s colour | batch colour changes, mono chrome |
| Spectra 6 (pigments) | signage, Inkplate, photo frames | up to 200 PPI, 6 inks | ~12-35 s, usually no partial | static content only |
| Black/white/red or yellow | small panels, shelf labels | varies | slow, at least 180 s apart | accent for one meaning only |

Colours arrive muted and shifted, so raise saturation and preview on the device. On few-ink panels choose from the native inks; dither areas for in-between shades, never text.

## Device classes

| Class | Screen | Input |
|---|---|---|
| E-reader (Kindle, Kobo, BOOX Go) | 6-7", 300 PPI (older 212), 16 greys | touch, some page keys |
| E-note (Supernote, reMarkable 2, BOOX Note) | 7.8-10.3", 226-300 PPI, 16 greys | pen and touch |
| Pocket (BOOX Palma, Hisense) | ~6", 16 greys | touch, keys |
| Embedded (Waveshare, TRMNL, Inkplate) | 1.5-7.5", ~125 PPI, 1-bit to 4 greys | buttons or none |
| Signage (Spectra 6) | 13-32", 94-200 PPI, 6 inks | none |

Reflective LCDs (Daylight and similar) are not e-ink: they have no waveforms or ghosting. Keep the contrast rules and drop the refresh rules.

## What is uncertain

Say so when it matters: clearing cadence (sources range from 5 to 50 updates), Kaleido colour timings, serif versus sans, how vendor mode names map to waveforms, and anything about Supernote or Paper Pro internals (community-reported). E Ink, Ratta, reMarkable, Amazon and Kobo publish no UI guidelines that we found; Onyx's is six short rules.

Sources: see "Display technology" and "Colour" in `SOURCES.md`.

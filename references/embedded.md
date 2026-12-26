# Embedded panels, dashboards and rendered images

Contents: Panel limits · GxEPD2 · Battery dashboards · Dashboard layout · Rendering images (TRMNL, Home Assistant, Kindle)

## Panel limits

Check the panel's own page first. Typical Waveshare guidance:

- Full refresh after every 5-10 partials, never partial forever: ghosting builds up and the panel can be damaged.
- Panels without partial refresh (most 3-colour and many colour ones): at least **180 s** between refreshes.
- Refresh at least once every 24 h. Clear to white before long storage.
- Example, 7.5" V2 (800 × 480): full 4 s, fast 1.5 s, partial 0.4 s, 4-grey 2.1 s.

## GxEPD2

- `display.epd2.hasFastPartialUpdate` says whether differential partial refresh exists. Without it, "partial" may still flash the whole screen.
- Partial windows align to 8 pixels: `x` and `w` in rotation 0 and 2, **`y` and `h` in rotation 1 and 3**. The library widens unaligned windows, which may wipe neighbouring content, so align the layout itself.
- Colour support changes by release (some 4-colour panels and GDEP073E01 have gained partial support). Check the README for the exact panel.
- Always use the `firstPage()` / `nextPage()` loop, and draw from saved values, not fresh sensor reads, since the loop body can run several times.

## Battery dashboards

**Waking every 10 minutes or more: do a full refresh on every wake.** It needs no counter and no memory of the previous image, and ghosts cannot build up. One flash every 10 minutes on a wall is rarely a problem, and Wi-Fi usually costs more battery than the panel.

Deep sleep restarts the program, so anything to be kept goes in RTC memory. Use `RTC_NOINIT_ATTR`: `RTC_DATA_ATTR` survives deep sleep but is reset by a crash, which is exactly when the last good reading matters.

```cpp
struct Saved { uint32_t magic; time_t at; Reading last; };
RTC_NOINIT_ATTR Saved saved;             // random bits after power-on, hence the magic number

void setup() {
  if (esp_reset_reason() == ESP_RST_POWERON || saved.magic != MAGIC) saved = {MAGIC};
  Reading r;
  if (readEverything(r)) {               // fetch first, paint once; every wait inside has a timeout
    saved.last = r;
    saved.at = time(nullptr);
  }
  display.init(115200, true, 2, false);
  display.setFullWindow();
  display.firstPage();
  do {
    display.fillScreen(GxEPD_WHITE);
    drawAll(saved);                      // includes "Updated HH:MM" and "Old after HH:MM"
  } while (display.nextPage());
  display.hibernate();                   // image stays with no power
  esp_deep_sleep(SLEEP_US);
}
```

- **Print the expiry, not only the time.** If the board dies, nothing repaints, so "Old after 14:20" has to be on the glass already. Set it a little after the next update is due.
- **Failed fetch**: keep the last values and say so in words: "OLD DATA from 14:05".
- **Hangs and crashes**: start a watchdog that reboots well after your longest timeout. After a crash, repaint with the old data marked and sleep, rather than running the same code at once. After a brownout, just sleep: another refresh drains the battery again.

**Waking more often**, or when the flash is unwelcome, use partial refresh with a clearing schedule:

- Count partials in the same RTC struct. In plain RAM the counter is zero on every wake and the panel is never cleared.
- Do a full refresh when the counter reaches 5-10, after power-on, after a crash, and always if `display.epd2.hasFastPartialUpdate` is false.
- Call `display.init(115200, false, 2, false)` so the image is kept. This is only valid if the panel kept its power.
- Some controllers lose their "previous image" memory in hibernate, and the first partial after waking then shows ghosts or noise. If so, go back to full refreshes.
- Skip the paint when nothing visible changed, but repaint before the printed expiry passes.

## Dashboard layout

- With partial refresh, static chrome (labels, borders) is drawn only on full refreshes. Volatile values sit together in one fixed, black-and-white block.
- One dominant number or fact, readable from the real viewing distance. Few items; no interaction means nobody can ask for more.
- Bold sans at 14 px or more on about 125 PPI panels. Bitmap fonts are crisper than scaled ones.
- Fixed-width slots sized for the longest value: "-12.5°", not "9°".
- Status in words and shape. On black/white/red panels, red marks one thing only, such as an alert.
- Always "Updated HH:MM, old after HH:MM", and the battery level when low.

## Rendering images

For TRMNL, Home Assistant or a Kindle showing an image: render HTML at native size, reduce the depth yourself, and check the result.

```bash
npx playwright screenshot --viewport-size=800,480 "file://$PWD/dash.html" raw.png
magick raw.png -colorspace Gray -threshold 50% -depth 1 PNG:out.png      # text and lines
magick identify -format '%wx%h %[bit-depth]-bit %k colours\n' out.png    # 800x480, 1-bit, 2 colours
```

- **Threshold text, dither photos.** `-monochrome` dithers everything, which puts speckle around letters. For mixed pages, dither the photo first (`-auto-level -dither FloydSteinberg -remap pattern:gray50`), place it in the HTML at exact pixel size, then threshold the page.
- 4-bit panels: keep 16 greys (`-colors 16`) rather than forcing 1-bit.
- TRMNL OG is 800 × 480, 1-bit or 2-bit. Its framework has layouts and `screen--1bit` / `screen--2bit` / `screen--4bit` classes; use them inside TRMNL plugins instead of custom CSS. Self-hosted BMP images must be exactly 800 × 480 at 1 bit.
- Look at `out.png` at real size before calling it done. Thin strokes break first.

Sources: see "Embedded panels" and "Dashboards and rendered images" in `SOURCES.md`.

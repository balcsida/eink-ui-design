# Web pages on e-ink

Start from `assets/eink.css`. It is scoped to `html[data-eink]`, so it can be added to an existing site without affecting other screens.

## Detecting e-ink

`@media (update: slow)` and `(monochrome)` are the right queries, but real e-reader browsers often don't report them, and at least one (PocketBook) reports a fast screen. Treat them as a hint, add the user agent as a second hint, and always give the user a visible, remembered switch that wins over both. BOOX and Supernote browsers look like ordinary Android, so for them the switch is the only reliable way.

Put this in `<head>`, before the stylesheets, so the page isn't painted twice. It is written in old syntax on purpose, for old Kindle browsers:

```html
<script>
(function () {
  var root = document.documentElement, saved = null;
  try { saved = localStorage.getItem('eink'); } catch (e) {}
  var ua = navigator.userAgent;
  // Old Kindles say "Kindle" to the server but not to scripts, hence the second test
  var reader = /Kindle|Kobo|PocketBook|Tolino/i.test(ua) || /Linux arm.*AppleWebKit\/53[0-5]\b/.test(ua);
  var hint = reader || (window.matchMedia && matchMedia('(update: slow), (monochrome)').matches);
  if (saved === '1' || (saved === null && hint)) {
    root.setAttribute('data-eink', '');
    // Some readers count physical dots: 1072 px across a 3.6 inch page, where 18px is tiny
    if (reader && !(window.devicePixelRatio > 1))
      root.style.fontSize = Math.max(18, Math.min(38, Math.round(root.clientWidth / 28))) + 'px';
  }
})();
</script>
```

If the page is *only* for e-ink, write `<html data-eink>` and keep just the font-size lines, without the `reader` test: scaling from the page width alone can't miss a device. Size everything else in `em` or `rem`, so text, buttons and spacing scale together.

## Old Kindle browsers

**Judge by model and browser, not by firmware version.** A Paperwhite 3 on firmware 5.16.2.1.1 still has a WebKit from about 2010 (531 to 534), while newer models have Chromium. On the old engine, as tested by one owner on that device:

- Only part of ES5 works. One arrow function, `const` or template literal is a parse error, and then *none* of the script runs. There is no `fetch`; use `XMLHttpRequest`.
- No flex, grid or custom properties. `position: fixed` and `sticky` behave as static.
- `navigator.userAgent` does not contain "Kindle"; only the HTTP header does. A script that looks for the name finds nothing, on exactly the device that needs it.
- The viewport meta tag is ignored and the page is 1072 px wide on a 3.6 inch screen, so an 18 px font is about 1.5 mm tall. Scale from the page width as above, or with width media queries, which do work. `localStorage` works too.

So use block layout, tables or `inline-block`, and make paging work with plain links (`?page=3`) where there is a server. Plain links are a good default for all e-ink pages anyway.

PhantomJS 1.9.8 is WebKit 534.34, close enough to catch parse errors and broken layout on a PC. Load the page in it at 1072 px wide (on current Linux, start it with `OPENSSL_CONF=/dev/null`), with the user agent an old Kindle gives to scripts: `Mozilla/5.0 (X11;; U; Linux armv7l; en-us) AppleWebKit/534.26 (KHTML, like Gecko) Version/5.0 Safari/534.26`.

## Patterns

**Paging in the browser.** Change page by swapping the content of one container, not by scrolling. Support buttons, `PageUp`/`PageDown` and arrow keys (hardware page keys often arrive as these), and put the page in the URL so the back button works.

**Patch, don't re-render.** Touch only nodes whose text really changed, and write all changes in one go:

```js
function patchText(node, next) { if (node.textContent !== next) node.textContent = next; }
```

For polling, wait for all requests (`Promise.allSettled`, or a counter on old engines), then patch once. Framework re-renders are fine if the resulting DOM is identical; keys that change on each render are not.

**No refresh control.** A page cannot request a clearing refresh; the device or its browser decides. Don't fake one by flashing the page black unless the user asks. It costs two large updates and may be rendered in a fast mode that clears nothing. Tell the user about the device's own setting instead (for example, BOOX E-Ink Center: per-app mode and full-refresh frequency).

**Anti-aliasing.** Text edges are grey. CSS can't reliably turn that off (`font-smooth` is non-standard), so for text that must be truly 1-bit, render an image on the server (`embedded.md`).

## Checking

Take a screenshot at device size and look at it reduced:

```bash
magick shot.png -colorspace Gray -colors 16 grey16.png   # e-reader
magick shot.png -colorspace Gray -threshold 50% bw.png   # what the fast mode keeps
```

Anything missing from `bw.png` disappears during fast updates.

Sources: see "Web" in `SOURCES.md`.

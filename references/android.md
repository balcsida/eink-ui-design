# Android on e-ink, and pen apps

Contents: Any device · BOOX refresh control · Pen apps on BOOX · Supernote · Reference apps

## Any device

- `android:overScrollMode="never"`. Replace the ripple with a state-list (or, in Compose, a custom `Indication` or `indication = null` plus an `interactionSource`) that inverts the control while pressed.
- Turn off window, activity and fragment transitions and `recyclerView.itemAnimator = null`. In Compose, avoid `animate*AsState`, `AnimatedVisibility` and `Crossfade`; pass `EnterTransition.None` / `ExitTransition.None` to navigation.
- Material components animate and use grey tonal fills by default. Use a fixed black/white colour scheme with dynamic colour and dark theme off, zero elevation, and explicit borders.
- Replace `Snackbar` and `Toast` with a fixed status line.
- Page lists: advance by one viewport without animation (`scrollToPosition`, not `smoothScrollToPosition`), and map volume and page keys.
- There is no standard way to detect e-ink. Check `Build.MANUFACTURER` for known makers and add a manual setting.
- Isolate vendor calls behind one small interface with a do-nothing default, so the app still runs elsewhere.

## BOOX refresh control

Dependencies `com.onyx.android.sdk:onyxsdk-device`, `onyxsdk-pen` and `onyxsdk-base` come from `http://repo.boox.com/repository/maven-public/`, not Maven Central. Check the current versions.

Imports: `com.onyx.android.sdk.api.device.EpdDeviceManager`, `com.onyx.android.sdk.api.device.epd.EpdController`, `com.onyx.android.sdk.api.device.epd.UpdateMode`.

Onyx calls `EpdController` "rather primitive" and recommends the `EpdDeviceManager` wrapper for app updates.

```java
// Page turns: partial, with a full clearing refresh every N
EpdDeviceManager.setGcInterval(5);
EpdDeviceManager.applyWithGCInterval(view, /* isTextPage */ true);

// Clear once, now: a menu closed, a scroll ended, an image page left
EpdController.repaintEveryThing(UpdateMode.GC);     // whole screen; the spelling is Onyx's
EpdController.invalidate(view, UpdateMode.GC);      // or one view

// Reduced-flash mode for text pages
EpdController.setViewDefaultUpdateMode(readerView, UpdateMode.REGAL);

// Fast mode only while something really moves
EpdDeviceManager.enterAnimationUpdate(true);
EpdDeviceManager.exitAnimationUpdate(true);   // then clear
```

**Don't use `EpdDeviceManager.applyGCUpdate(view)` for a one-off clear**, although Onyx documents it. In device SDK 1.3.7 it only sets the view's *default* mode to `GC` on Snapdragon and RK32xx models, so every later update of that view flashes until something resets it. On unrecognised devices it does nothing. `applyWithGCInterval` is safe, because its next call sets the mode again.

`repaintEveryThing(UpdateMode)` appears in Onyx's demo, not in its docs. Check it on the target device.

| `UpdateMode` | Meaning (Onyx) | Use |
|---|---|---|
| `DU` | black/white | press states, small toggles |
| `DU_QUALITY` | DU with dither | |
| `GU` | 16-grey partial, the default | general UI |
| `REGAL` | 16-grey partial for text pages (`REGAL_D` is now the same) | reading |
| `GC` | 16-grey full, clears ghosts | clearing |
| `ANIMATION` | black/white, faster and lower quality than DU | scroll, drag |
| `ANIMATION_QUALITY` | animation with dither | |
| `GU_FAST`, `GC4` | deprecated | avoid |

What bites:
- Users can override any app's mode in the BOOX E-Ink Center, so your request may lose. Design so the UI survives that.
- Behaviour differs between models. The demo repo has reports of `enterAnimationUpdate` doing nothing on some. Test on the target.
- A clearing refresh requested before the new frame is drawn clears the old one. Post it after the layout settles.
- WebView: `EpdController.setWebViewContrastOptimize(webView, true)` keeps it out of A2.

## Pen apps on BOOX

Normal view drawing is too slow for ink. `TouchHelper` lets the firmware draw strokes directly:

```java
touchHelper = TouchHelper.create(surfaceView, rawInputCallback)
    .setStrokeWidth(3.0f)
    .setLimitRect(inkArea, excludeRects)   // toolbars go in excludeRects
    .openRawDrawing();
touchHelper.setRawDrawingEnabled(true);    // false = pause
// onDestroy: touchHelper.closeRawDrawing()
```

**While raw drawing is enabled the screen does not refresh.** Most pen-app bugs come from this one fact: menus that don't appear, ink landing under popups, toolbars that look stuck.

- **Pause before any UI change over or near the ink area**, resume after it is gone and repainted.
- **Give the switch one owner.** Popups, pans, surface recreation, `onResume` and tool changes all want to toggle it, and independent callers re-enable it behind an open popup. Keep a set of reasons to be paused; enable only when it is empty:

```kotlin
class InkGate(private val setInk: (Boolean) -> Unit) {
    private val holds = mutableSetOf<String>()
    fun hold(reason: String) { holds += reason; setInk(false) }
    fun release(reason: String) { holds -= reason; if (holds.isEmpty()) setInk(true) }
}
```

  Every caller goes through it, including lifecycle and surface callbacks. Release on *every* way a popup can close: outside tap, back, item chosen, activity paused.
- **After pen-up**, commit the stroke to your own bitmap and repaint through the normal path. `RawInputCallback.onPenUpRefresh(RectF)` gives the box to repaint. Onyx's demo sets `UpdateMode.HAND_WRITING_REPAINT_MODE` on the view for that repaint, then calls `EpdController.resetViewUpdateMode(view)`.
- **Pausing removes the live ink.** The firmware draws it on its own layer, which goes when raw drawing stops, and the panel then shows what your `SurfaceView` holds. So the app must be able to redraw every stroke itself, or the page looks blank under the first menu.
- **Order on closing a popup**: remove popup → repaint → clear if it covered a lot → wait → release the gate. Re-enabling at once can lose the repaint. The app Notable measured about 300 ms on mono and 500 ms on colour models.
- **Create `TouchHelper` only on an Onyx device**, and handle failure even there. Elsewhere, fall back to drawing from `MotionEvent`s.

On any device:
- Toolbar fixed and outside the ink area. Mark the current tool with a thick bar or border, since inversion means "pressed".
- Undo and redo as buttons. Lasso moves show an outline and commit on release.
- Reject palm touches while the pen is near, and check that this doesn't also block the toolbar for fingers.
- Pen hover changes nothing on the screen.

## Supernote (Nomad, Manta)

- **No public refresh API and no public low-latency pen API** for third-party Android apps. The Onyx SDK does not work here. The user can clear the screen by hand with the sidebar swipe.
- So reduce ghosts by design: new full pages instead of overlays, solid backgrounds, few partial changes, no large black areas that come and go. One community reader redraws the full screen every 8 page turns; whether a redraw triggers a clearing waveform depends on firmware, so present it as something to test.
- Official extension route: React Native plugins with `sn-plugin-lib`, starting from `@supernote-plugin/sn-plugin-template`, on firmware Chauvet 3.30.45 (October 2026) or later. See docs.supernote.com/en/first-plugin. A plugin adds to Supernote's own Note and Document apps, so it is a different product, not a port.
- **Unofficial fast ink exists.** Two open-source apps, MonoPaint and AnimInk, reach the firmware's pen engine through the hidden `View.getPWInterFace()` by reflection. MonoPaint also calls the hidden `View.setEinkUpdateMode(int, int)`. Ratta documents neither, and MonoPaint records different behaviour per model and firmware build. Offer it only as an opt-in with a plain Android fallback, and tell the user it can break with any update.
- Nomad: 7.8", 1404 × 1872, 300 PPI, no frontlight, EMR pen, Android 11 without Google services.
- Doze suspends the network when idle, so live data goes stale. Show its time.

## Reference apps

KOReader (configurable full-refresh rate with a separate one for night mode, flashes on image pages) and EinkBro (page buttons, volume keys, no animation) are good models to copy.

Sources: see "Android and BOOX" and "Supernote" in `SOURCES.md`.

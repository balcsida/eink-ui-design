# Sources

Every reference behind this skill, grouped by the file that uses it.

- **R1 to R70** are the source numbers in [the research report](docs/research-report.md) the skill started from.
- **✓** means the page or code was opened while building or testing the skill. The others are cited on the report's word.
- Links were checked on 2026-12-26. Exceptions are noted. APKPure, Adafruit and Crowd Supply refused the automated check, so those three are unconfirmed.

## Display technology

For waveforms, refresh, ghosting.

- [epaper-components.dev: How e-paper partial refresh works](https://epaper-components.dev/guides/partial-refresh/) (R1)
- [gnzzz/IT8951: waveform modes](https://github.com/gnzzz/IT8951/blob/master/docs/enums/_it8951_.waveform.md) (R2)
- [E Ink VB3300-NCB 13.3" kit manual](<https://shopkits.eink.com/en/download/0223011714bb676200/User%20Manual%20-%2013.3''ePaper%20Display%20(VB3300-NCB).pdf>) (R3)
- [E Ink VB3300-NCB 13.3" kit manual, mirror](<https://www.eink-shopkits.wdd.idv.tw/en/download/0223011714bb676200/User%20Manual%20-%2013.3''ePaper%20Display%20(VB3300-NCB).pdf>) (R4)
- [Waveshare: 5inch e-Paper FAQ](https://docs.waveshare.com/5inch_e-Paper/FAQ) (R5)
- [Tech Champion: How E Ink displays mimic real paper](https://tech-champion.com/hardware/how-e-ink-displays-mimic-real-paper-physics-waveforms-and-firmware/) (R16)
- [inkframe.net: E-paper waveform modes glossary](https://inkframe.net/en/guides/e-paper-waveform-modes-glossary) (R17)
- [iTechGuides: Reduce e-ink ghosting and refresh flicker](https://www.itechguides.com/e-ink-ghosting-and-black-flashes-how-to-reduce-both-without-damaging-the-screen/) (R21)
- [TradeAider: E-reader ghosting and page-turn latency QC guide](https://www.tradeaiders.com/e-readers-e-ink-display-ghosting-artifact-benchmarking-and-page-turn-latency-standards.html) (R70)

## Colour

For Kaleido, Gallery, Spectra.

- [The eBest eReader: E Ink Gallery 3 and Spectra 6](https://thebestereader.com/technology/e-ink-gallery/) (R14)
- [Soldered / Crowd Supply: Inkplate 13SPECTRA and the Spectra 6 panel](https://www.crowdsupply.com/soldered/inkplate-13spectra/updates/features-of-e-inks-spectra-6-panel-and-tales-from-our-time-at-lopec-2026) (R18)
- [Adafruit: Exploring dithering on Spectra 6](https://blog.adafruit.com/2026/01/05/beyond-6-colors-exploring-dithering-on-spectra-6-color-e-ink-displays/) (R30)
- [Notetech Hub: BOOX Note Air 4 C review](https://notetechhub.com/boox-note-air-4-c-review-the-android-e-ink-tablet-that-does-almost-everything/) (R27)
- [pfjarschel: reMarkable Paper Pro ghostbuster](https://github.com/pfjarschel/remarkable-paperpro-ghostbuster-reloaded) (R24)
- [Svartling: reMarkable Pure compared with Paper Pro](https://www.svartling.net/2026/05/the-e-ink-dilemma-why-remarkable-pures.html) (R25)

## Design guidance

For the visual and interaction rules in `SKILL.md`.

- [epaper-components.dev: Designing interfaces for e-ink](https://epaper-components.dev/guides/designing-for-eink/) (R13)
- [Within Intent: How to design for e-ink devices](https://www.withintent.com/blog/e-ink-design/) (R12)
- ✓ [Onyx: E-ink develop guide](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/Eink-Develop-Guide.md) (R10)
- [KOReader user guide](https://koreader.rocks/user_guide/) (R28)
- [KOReader user guide, copy on Scribd](https://www.scribd.com/document/595238502/koreader-user-guide) (R62)
- [Futurion: Set up KOReader on a BOOX tablet](https://futurion.blog/how-to-set-up-koreader-on-a-boox-tablet-page-buttons-refresh-fonts-and-progress-sync/) (R37)
- [Futurion: KOReader settings for manga and comics](https://futurion.blog/koreader-settings-for-manga-and-comics-cbz-files-right-to-left-page-turns-and-contrast-on-e-ink/) (R61)
- [EinkBro: Android browser for e-ink (lkant8/browser)](https://github.com/lkant8/browser) (R35)
- [EinkBro on APKPure](https://m.apkpure.com/einkbro-fast-light-browser/info.plateaukao.einkbro) (R40)
- [MobileRead: EInk Browser v8.0 thread](https://www.mobileread.com/forums/showthread.php?p=4107190) (R58)
- [balcsida/supernote-nomad-no-sleep-refresh](https://github.com/balcsida/supernote-nomad-no-sleep-refresh) (R41)
- [W3C: Understanding WCAG 1.4.1, Use of Color](https://www.w3.org/WAI/WCAG22/Understanding/use-of-color.html)

## Web

For `references/web.md` and `assets/eink.css`.

- ✓ [W3C: Media Queries Level 4 (`update`, `monochrome`)](https://www.w3.org/TR/mediaqueries-4/)
- ✓ [Thor Galle: Documentation for the Kindle browser (Paperwhite 3, firmware 5.16.2.1.1)](https://thorgalle.me/notes/documentation-for-the-kindle-browser)
- ✓ [Grumpy Blog: Kindle Paperwhite browser](https://blog-59k.pages.dev/en/kindle_paperwhite_browser)
- ✓ [abrahamnm/filesync.koplugin PR 62: how the Kobo browser identifies itself](https://github.com/abrahamnm/filesync.koplugin/pull/62)
- [r-cha/r-cha PR 9: readable on Kindle browsers](https://github.com/r-cha/r-cha/pull/9) (R26)
- [thorsten-klein/logic-puzzles PR 32: PocketBook detection](https://github.com/thorsten-klein/logic-puzzles/pull/32) (R33)
- [orhunakkan/agentic-library issue 175: e-ink display mode](https://github.com/orhunakkan/agentic-library/issues/175) (R49)
- [theoden8/webspace_app PR 1164: `update` and `monochrome` answers](https://github.com/theoden8/webspace_app/pull/1164) (R50)
- [rbioteau/patra issue 176: ghosts after a page turn](https://github.com/rbioteau/patra/issues/176) (R51)
- ✓ [PhantomJS builds (WebKit 534.34 stand-in used for testing)](https://github.com/Medium/phantomjs/releases)

## Android and BOOX

For `references/android.md`.

- ✓ [Onyx SDK demo repository and README](https://github.com/onyx-intl/OnyxAndroidDemo)
- ✓ [Onyx: EPD update mode](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/EPD-Update-Mode.md)
- ✓ [Onyx: EPD screen update](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/EPD-Screen-Update.md)
- ✓ [Onyx: EpdDeviceManager](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/EpdDeviceManager.md)
- ✓ [Onyx: EpdController](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/EpdController.md) (R52)
- ✓ [Onyx: EPD touch](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/EPD-Touch.md)
- ✓ [Onyx: Pen SDK](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/Onyx-Pen-SDK.md) (R42)
- ✓ [Onyx: Scribble API](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/Scribble-API.md)
- ✓ [Onyx: Base SDK](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/doc/Onyx-Base-SDK.md) (R53)
- ✓ [Onyx demo: `EpdDemoActivity.java`](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/app/OnyxAndroidDemo/src/main/java/com/android/onyx/demo/EpdDemoActivity.java)
- ✓ [Onyx demo: `ScribblePenUpRefreshDemoActivity.java`](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/app/OnyxPenDemo/src/main/java/com/onyx/android/eink/pen/demo/scribble/ui/ScribblePenUpRefreshDemoActivity.java)
- ✓ [Onyx demo: `PartialRefreshRequest.java`](https://github.com/onyx-intl/OnyxAndroidDemo/blob/master/app/OnyxPenDemo/src/main/java/com/onyx/android/eink/pen/demo/scribble/request/PartialRefreshRequest.java)
- ✓ [Onyx Maven repository: `onyxsdk-device` 1.3.7, disassembled to see what `applyGCUpdate` does](http://repo.boox.com/repository/maven-public/com/onyx/android/sdk/onyxsdk-device/maven-metadata.xml)
- [Onyx demo repository: issues](https://github.com/onyx-intl/OnyxAndroidDemo/issues) (R54)
- [Context7: Onyx Android demo](https://context7.com/onyx-intl/onyxandroiddemo) (R9)
- [androidli/OnyxAndroidSDK: legacy `EpdController.java`](https://github.com/androidli/OnyxAndroidSDK/blob/master/src/com/onyx/android/sdk/device/EpdController.java) (R55)
- ✓ [Ethran/notable PR 394: one owner for raw drawing](https://github.com/Ethran/notable/pull/394) (R43)
- ✓ [Ethran/notable: raw drawing notes (300 ms and 500 ms waits)](https://github.com/Ethran/notable/blob/main/docs/raw-drawing.md)
- ✓ [Ethran/notable: `einkHelper.kt`](https://github.com/Ethran/notable/blob/main/app/src/main/java/com/ethran/notable/editor/utils/einkHelper.kt)
- [0x696c757a696f/notate PR 20: ink under the settings popup](https://github.com/0x696c757a696f/notate/pull/20) (R44)
- [BOOX forum: No pen lag for third-party note apps](http://bbs.onyx-international.com/t/feature-request-pipe-dream-no-pen-lag-for-3rd-party-note-apps/1942/10) (R45): did not respond on 2026-12-26
- [koreader/android-luajit-launcher PR 250: Qualcomm EPD controller](https://github.com/koreader/android-luajit-launcher/pull/250) (R19)
- ✓ [koreader/android-luajit-launcher: `QualcommEPDController.kt`](https://github.com/koreader/android-luajit-launcher/blob/master/app/src/main/java/org/koreader/launcher/device/epd/qualcomm/QualcommEPDController.kt)
- [koreader/koreader-base PR 1221](https://github.com/koreader/koreader-base/pull/1221) (R56)
- [BOOX Go 10.3 user manual](https://ebookreader.dk/images/upload/Onyx%20BOOX%20Go%2010%203%20User%20Manual.pdf) (R8)
- [BOOX Go Color 7 Gen II user manual](https://ebookreader.dk/images/upload/Onyx%20BOOX%20Go%20Color%207%20Gen%20II%20User%20Manual.pdf) (R20)
- [Tifan: BOOX refresh modes explained](https://www.tifan.ca/guides/boox-refresh-modes-explained) (R57)

## Supernote

For `references/android.md`.

- ✓ [Supernote developer docs](https://docs.supernote.com/en) (R11)
- ✓ [Supernote: Your first plugin](https://docs.supernote.com/en/first-plugin) (R47)
- ✓ [Supernote: How plugins work](https://docs.supernote.com/en/principle)
- ✓ [Supernote: Plugin environment](https://docs.supernote.com/en/environment)
- ✓ [Supernote: Manta and Nomad changelog](https://support.supernote.com/change-log/changelog-for-manta-and-nomad) (R22)
- ✓ [mpdairy/monopaint: supported tablets and firmware](https://github.com/mpdairy/monopaint/blob/main/docs/DEVICES.md)
- ✓ [mpdairy/monopaint: `NativePen.java` (hidden pen engine)](https://github.com/mpdairy/monopaint/blob/main/app/src/main/java/io/github/mpdairy/monopaint/NativePen.java)
- ✓ [YoramDevGH/AnimInk: `SupernotePenEngine.java` (hidden pen engine)](https://github.com/YoramDevGH/AnimInk/blob/main/app/src/main/java/com/illou/animink/SupernotePenEngine.java)
- [ofples/supernote-plugin-research](https://github.com/ofples/supernote-plugin-research) (R46)
- [taoist22/sn-links](https://github.com/taoist22/sn-links) (R48): the repository returned "not found" on 2026-12-26
- [wolfsolver/supernote-sudoku-plugin](https://github.com/wolfsolver/supernote-sudoku-plugin) (R34)
- [vieitesss/tt issue 1: a text UI on the Nomad](https://github.com/vieitesss/tt/issues/1) (R23)
- [mihaiCroitoru/SupernoteReader](https://github.com/mihaiCroitoru/SupernoteReader) (R59)
- ✓ [Sideload apps onto a Supernote device](https://code.adonline.id.au/sideload-apps-onto-a-supernote-device/) (R60)

## Embedded panels

For `references/embedded.md`.

- [Waveshare: ESP32 e-paper tutorial](https://docs.waveshare.com/ESP32-Peripheral-Tutorials/Display/E-Paper) (R7)
- [Waveshare: 1.54inch e-Paper manual](https://www.waveshare.com/wiki/1.54inch_e-Paper_Module_Manual) (R6)
- [Waveshare: 1.54inch e-Paper (E) FAQ](https://docs.waveshare.com/1.54inch_e-Paper_E/FAQ) (R64)
- [Waveshare: 1.64inch e-Paper (G) manual](<https://www.waveshare.com/wiki/1.64inch_e-Paper_Module_(G)_Manual>) (R15)
- [Waveshare: 4inch e-Paper HAT+ (E) manual](<https://www.waveshare.com/wiki/4inch_e-Paper_HAT+_(E)_Manual>) (R63)
- [Waveshare: 7.5inch e-Paper HAT manual](https://www.waveshare.com/wiki/7.5inch_e-Paper_HAT_Manual) (R65)
- ✓ [ZinggJM/GxEPD2 and its README](https://github.com/ZinggJM/GxEPD2)
- ✓ [ZinggJM/GxEPD2: `GxEPD2_BW.h`](https://github.com/ZinggJM/GxEPD2/blob/master/src/GxEPD2_BW.h)
- [ZinggJM/GxEPD2: GFX example](https://github.com/ZinggJM/GxEPD2/blob/master/examples/GxEPD2_GFX_Example/GxEPD2_GFX_Example.ino) (R66)
- [ZinggJM/GxEPD2 discussion 161: partial update on GDEP073E01](https://github.com/ZinggJM/GxEPD2/discussions/161) (R67)
- ✓ [Arduino forum: GxEPD2 displays with deep sleep and partial updates](https://forum.arduino.cc/t/gxepd2-displays-that-work-with-deep-sleep-and-partial-updates/1311601)
- ✓ [Espressif: ESP-IDF memory types](https://docs.espressif.com/projects/esp-idf/en/stable/esp32/api-guides/memory-types.html)
- ✓ [Espressif: `esp_attr.h` (what survives sleep and restart)](https://github.com/espressif/esp-idf/blob/master/components/esp_common/include/esp_attr.h)

## Dashboards and rendered images

For `references/embedded.md`.

- [TRMNL framework 3.4: colour palettes](https://trmnl.com/framework/docs/3.4/color_palettes.md) (R29)
- [TRMNL framework 3.4: enhancement guide](https://trmnl.com/framework/docs/3.4/v3_enhancement_guide) (R32)
- [TRMNL: Screen templating](https://docs.trmnl.com/go/private-plugins/templates) (R31)
- [Computing for Geeks: E-ink Home Assistant dashboard](https://computingforgeeks.com/build-e-ink-dashboard/) (R68)
- [stiles/trmnl: plugins and notes](https://github.com/stiles/trmnl) (R69)
- [chorsnell/moonreader-dashboard PR 99: TRMNL plugin](https://github.com/chorsnell/moonreader-dashboard/pull/99) (R36)
- [Kieran Klaassen: TRMNL image generator skill](https://gist.github.com/kieranklaassen/ea63f29e62a4634c0b8533a459b9cc69) (R38)
- [Molt Bot Den: TRMNL skill](https://moltbotden.com/skills/trmnl) (R39)

## Opened in the test runs only

Read by the test agents. The skill takes no rule from them.

- ✓ [Espressif: ESP-IDF system time](https://docs.espressif.com/projects/esp-idf/en/stable/esp32/api-reference/system/system_time.html)
- ✓ [mpdairy/monopaint wiki](https://github.com/mpdairy/monopaint/wiki)
- ✓ [dwongdev/sugoi-supernote](https://github.com/dwongdev/sugoi-supernote)
- ✓ [eWritable: Supernote Nomad](https://ewritable.net/brands/ratta-supernote/tablets/supernote-a6-x2-nomad/)

## Where the skill departs from the report

These points in the report did not hold up, so the skill says something else:

- **Clearing a BOOX screen.** The report lists `EpdDeviceManager.applyGCUpdate(view)`. In device SDK 1.3.7 that call changes the view's default mode instead of clearing once.
- **Onyx's update-mode page.** The report could not open `EPD-Update-Mode.md`. It is available, and the mode table comes from it.
- **Old Kindles.** The report treats firmware 5.16 and later as modern. A Paperwhite 3 on 5.16.2.1.1 still has the old engine.
- **ESP32 counter.** The report keeps the partial-refresh counter in ordinary memory, which deep sleep wipes.
- **Partial refresh on colour panels.** The report says 6-colour and 7-colour panels have none. GxEPD2 has since added it for GDEP073E01.
- **Hover.** The report says hover does not exist. Active pens do hover, so the rule became "never repaint on hover".
- **The CSS sample.** It has an invalid block and relies on custom properties, which old Kindles lack.

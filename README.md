# eink-ui-design

A skill for Claude that designs, builds and reviews user interfaces for e-ink screens: e-readers, e-notes, BOOX and Supernote apps, ESP32 panels, TRMNL and Home Assistant dashboards, and colour e-paper.

Ordinary web and mobile habits work badly on these screens. Animation smears, grey text disappears, and small updates leave ghosts. The skill gives Claude the rules that follow from how the panel works, plus code for each platform.

## Install

```bash
git clone https://github.com/balcsida/eink-ui-design ~/.claude/skills/eink-ui-design
```

Claude Code picks it up in the next session. Ask for something with an e-ink target ("make this page work on my Kobo") or type `/eink-ui-design`.

## What is inside

| Path | Contents |
|---|---|
| `SKILL.md` | The model, design rules, refresh policy and checklist |
| `references/web.md` | Web pages, old Kindle browsers, detection script |
| `references/android.md` | BOOX refresh control, pen apps, Supernote |
| `references/embedded.md` | ESP32 with GxEPD2, dashboards, rendered images |
| `references/display-tech.md` | Waveforms, colour panels, device classes |
| `assets/eink.css` | Baseline stylesheet |
| `evals/` | Test tasks and their checks |
| `SOURCES.md` | Every reference used |
| `docs/research-report.md` | The research report the skill started from, unchanged |

Where the skill and the report disagree, follow the skill. [SOURCES.md](SOURCES.md) lists the differences and why.

## Limits

- Nothing here has been tested on a real e-ink screen. Page checks ran in an old WebKit on a PC.
- Timings and refresh intervals are starting points. Panel, firmware and temperature all change them.
- The Supernote pen engine described in `references/android.md` is undocumented and can break with any firmware update.

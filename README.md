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

## Test results

Claude did each task in `evals/` with and without the skill, one run each. The numbers are checks passed.

| Task | With the skill | Without |
|---|---|---|
| Battery weather station on an ESP32 | 8/8 | 8/8 |
| Reading list page for a Kindle and a Kobo | 10/10 | 9/10 |
| Pen app for BOOX and Supernote | 10/10 | 8/10 |
| Kids' chores page for a Kobo on the fridge | 8/8 | 7/8 |

Claude already does well on these without the skill, so the gain is small. Without it, Claude missed touch feedback in two tasks, large enough buttons in one, and a check for non-BOOX devices in one.

The checks were written together with the skill, and a few were added or reworded after the first results, so don't read this as an independent benchmark. An earlier version of the skill got 9/10 on the reading list, because its detection script missed old Kindles. The 10/10 is from after that fix.

## Limits

- Nothing here has been tested on a real e-ink screen. Page checks ran in an old WebKit on a PC.
- Timings and refresh intervals are starting points. Panel, firmware and temperature all change them.
- The Supernote pen engine described in `references/android.md` is undocumented and can break with any firmware update.

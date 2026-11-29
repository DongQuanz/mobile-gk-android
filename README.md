<div align="center">

**English · [Tiếng Việt](README.vi.md)**

<img src="docs/images/readme-banner.svg" width="100%" alt="ExpoFlow — Interactive Conference Map">

**180 locations · One Canvas · Native Android**

[Watch the 2:34 demo](https://youtu.be/lIN6iTr8boc) &nbsp; · &nbsp; [Run the app](#build-and-run) &nbsp; · &nbsp; [Validation](#validation) &nbsp; · &nbsp; [AI log](#ai-agent-usage-log)

</div>

# Interactive Conference Map

ExpoFlow is a native Android application for exploring a scientific conference venue. A single custom Canvas renders 180 locations in a 2.5D floor plan. Visitors can pan, pinch to zoom, inspect sessions and research posters, save interests, and make mock session registrations through an expandable Bottom Sheet.

An individual midterm project for **Mobile Software Development**, using the conference/exhibition venue topic. The application interface is in Vietnamese; the documentation is available in English and Vietnamese.

| Submission | Details |
| --- | --- |
| Student | **Ngô Nguyễn Đông Quân · 24120505 · 24TN** |
| Topic | Scientific conference map: halls, meeting rooms, and poster areas |
| Deadline | 30 November 2026, 00:00 ICT (UTC+7) |
| Stack | Java 17, Android Custom View/Canvas, AppCompat, Material Components, Lifecycle |
| Runtime data | Local mock conference; 164 attributed ACL 2024 papers; no network required |
| Repository | [DongQuanz/mobile-gk-android](https://github.com/DongQuanz/mobile-gk-android), public as verified on 29 November 2026 |
| Video | [YouTube · 2:34](https://youtu.be/lIN6iTr8boc), student voiceover |
| Evidence | [Test plan and results](docs/TEST_PLAN.md) · [Detailed AI log](docs/AI_LOG.md) · [UX specification](design/UX_DESIGN.md) |

## Contents

[Experience](#experience) · [Design](#interaction-design) · [Setup](#build-and-run) · [Architecture](#architecture) · [Data](#data-and-attribution) · [Coordinates](#coordinates-and-hit-testing) · [State](#state-management) · [Performance](#performance) · [Validation](#validation) · [Demo](#video-demo) · [Coursework checklist](#coursework-requirements) · [AI log](#ai-agent-usage-log)

## A look inside

API 36 emulator screenshots, captured on 29 November 2026.

| Venue overview | Poster area B | Search results |
| :---: | :---: | :---: |
| <img src="docs/images/01-overview-portrait.png" width="240" alt="Venue overview with hall H3 selected"> | <img src="docs/images/02-zone-b-zoomed.png" width="240" alt="Poster area B at a closer zoom level"> | <img src="docs/images/04-results-portrait.png" width="240" alt="An accent-insensitive search returns 42 results"> |

| Landscape layout | Results and registration |
| :---: | :---: |
| <img src="docs/images/03-landscape-selected.png" width="400" alt="Landscape map with poster B-22 selected and the sheet on the right"> | <img src="docs/images/05-results-landscape.png" width="400" alt="Results tab in landscape with B-17 selected and session P-B registered"> |

## Experience

- **Explore the venue.** Four halls, eight meeting rooms, and 168 poster boards across four areas. Shallow side faces and shadows give the map depth; entrances, aisles, reception, and information markers help orientation. Four session states use colors and symbols: open, full, closed, and no session. Tap the compact legend for the full explanation.
- **Move and select.** Bounded one-finger pan, two-finger zoom around the gesture focus, and +/− controls. Tap an object to inspect it; tap again or tap empty space to deselect. At overview scale, tapping a poster area's background zooms into that area. Animated Reset View preserves selection and filters.
- **Search and filter.** Search location codes/names, session titles/chairs, and paper titles/authors, ignoring case and Vietnamese accents. Filter by type, area, topic, availability, or saved interests. Conditions, result counts, out-of-filter interests, clearing actions, and empty results are explicit. Nonmatches remain dimmed and can still be inspected.
- **Use the Bottom Sheet.** A persistent summary shows the selection, status, and interest/registration actions. Expand for scrollable Details and Interests tabs. Filtering adds Results, with matching locations in map order. Selecting a row focuses its location and preserves the tab/valid scroll position. Clearing the last filter returns Results to Details and retains user data. The tab strip scrolls when space is limited.
- **Save and register.** Interests are separate from mock registrations. Register each session once, including sessions shared by multiple poster boards. Full, closed, or unscheduled locations explain why registration is unavailable. Removal/cancellation offers Undo; registration uses an inline confirmation card.
- **Rotate and continue.** Selection, interests, registrations, filters, open filter group, tab, sheet level, pending confirmation, and camera survive recreation. Portrait and landscape use dedicated layouts.

The conference “SciConf 2026”, rooms, schedule, chairs, capacities, and registrations are simulated. Poster metadata is real and attributed below. A minimap and durable registration storage beyond the application lifecycle are outside the implemented scope.

## Interaction design

The map occupies **2000 × 1360 world units**. Four halls sit above four poster areas, each with a 7 × 6 grid. Eight meeting rooms sit below them. A 120-unit main aisle connects the entrance with north and south corridors. Decorative markers are excluded from the 180 interactive objects.

In portrait, search/filter chips sit above the map. The collapsed sheet measures its own header height (about 170 dp on the reference emulator). Expanded height is `min(60% of height, height − toolbar − 160 dp)`. Reset follows the sheet edge; zoom controls and the compact legend hide while expanded.

In landscape, the sheet sits on the lower right, width `min(360 dp, half the screen width)`. Camera fitting uses the unobscured area to its left. Labels reveal more detail at closer zoom. Canvas text keeps a stable screen size and follows system font scaling up to 1.3×; labels that do not fit are omitted or replaced by `+ = × —` status symbols.

See the [UX specification](design/UX_DESIGN.md) and [initial browser sketch](design/ux-sketch.html). The sketch is a design reference; the screenshots show the implemented application.

## Build and run

Requirements: **JDK 17 or newer**, Android SDK Platform **36**, Build Tools **36.0.0**, and Android **8.0 / API 26** or newer. Gradle Wrapper **9.6.0** and Android Gradle Plugin **9.4.1** are pinned. Workstation validation used JDK 21.

```bash
git clone https://github.com/DongQuanz/mobile-gk-android.git
cd mobile-gk-android
```

Open the repository directory containing `settings.gradle` in Android Studio. Select a suitable Gradle JDK, install missing SDK components, sync, and run module `app`. Android Studio creates a machine-specific `local.properties`, excluded from Git.

For command-line builds, set `JAVA_HOME` to the JDK and `ANDROID_HOME` to the SDK, then run from the repository root:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat lintDebug
.\gradlew.bat installDebug
```

Installation requires a connected device/running emulator. On macOS/Linux use `sh ./gradlew` instead of `.\gradlew.bat`. The first build needs Internet for Gradle and dependencies from Google Maven/Maven Central: AppCompat 1.7.1, Material 1.13.0, Lifecycle 2.9.4.

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. Launch **ExpoFlow** after installation. The running app does not require network access.

## Architecture

```text
app/src/
├── main/
│   ├── java/vn/edu/mobile/spatialmap/
│   │   ├── MainActivity.java, MapViewModel.java
│   │   ├── model/    Bounds, MapObject, PosterZone, Session,
│   │   │             PosterPresentation, ConferenceData, AclPapers
│   │   ├── state/    ConferenceState, MapFilter, SearchIndex
│   │   └── map/      MapCamera, HitTester, ConferenceMapView
│   └── res/          shared/landscape layouts, strings, styles, vectors
├── test/             CoreChecks.java
└── androidTest/      MapSmokeInstrumentation.java,
                      MapPerformanceChecks.java, DemoTouchOverlay.java
design/               UX_DESIGN.md, ux-sketch.html
docs/                 AI_LOG.md, TEST_PLAN.md, images/, measurements/
tools/acl/            poster-data generation scripts
gradle/wrapper/       pinned distribution and wrapper JAR
```

| Layer | Components | Responsibility |
| --- | --- | --- |
| Data | `model/` | Plain Java immutable fields and read-only collections; independent of Android rendering. |
| State | `ConferenceState`, `MapFilter`, `SearchIndex`, `MapViewModel` | Business rules and shared state. ViewModel applies commands, saves through `SavedStateHandle`, and emits one `LiveData` update. |
| Rendering/gestures | `MapCamera`, `HitTester`, `ConferenceMapView` | Camera math, world hit-testing, one Canvas, gesture callbacks. The View reads state without mutating data. |
| UI | `MainActivity`, XML | Sends ViewModel commands; renders map, filters, counts, tabs, summary, and sheet from the same state. |

Canvas selection updates the sheet; choosing a list row focuses/highlights the Canvas object. Both directions use shared state. Root views handle system bar, cutout, and keyboard insets. Portrait/landscape layouts reuse common includes.

## Data and attribution

`ConferenceData.createDemo()` creates **180 locations, 4 poster areas, 14 sessions, and 164 papers** in a shared 09:00–10:30 demo time slot. Eight sessions are open, three full, and three closed. R6/R8 and D-39…D-42 have no session. Stable IDs connect location geometry, area, session, and optional paper. Boards in one poster session share its capacity.

Titles, authors, affiliations, and abstracts come from [ACL Anthology](https://aclanthology.org/), *Proceedings of the 62nd Annual Meeting of the Association for Computational Linguistics (Volume 1: Long Papers)*, ACL 2024, via [`data/xml/2024.acl.xml`](https://github.com/acl-org/acl-anthology/blob/master/data/xml/2024.acl.xml), under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/); see the [Anthology copyright policy](https://aclanthology.org/faq/copyright).

Changes: normalize whitespace, limit authors to five plus “et al.” and affiliations to two, and select/group papers by title keywords into question answering/retrieval, multilinguality/translation, LLM safety/reliability, and multimodality/dialogue. Each paper's Anthology identifier appears in the sheet. **Room, board, session, and time assignments are simulated; they are not the ACL 2024 program or the authors' actual schedule.**

Bundled data is in `model/AclPapers.java`; [reproduction scripts](tools/acl/) are included and are not needed to run the app.

## Coordinates and hit-testing

Input pixels are converted to dp by device density. `MapCamera` uses screen dp, scale `s > 0`, and translation `(tx, ty)`. Canvas applies density once, then the same camera transform:

```text
screenX = worldX * s + tx       worldX = (screenX - tx) / s
screenY = worldY * s + ty       worldY = (screenY - ty) / s
```

Effective viewport `V` excludes overlays: the current sheet edge in portrait, the sheet column in landscape, and the results strip while filtering. Canvas still draws behind rounded sheet corners.

```text
V = [insetLeft, insetTop, width - insetRight, height - insetBottom]
fitScale = min(V.width / 2080, V.height / 1440)
maxScale = 2.5
```

For zoom, find the world point under the old focus, then set `tx = focusX − worldX * newScale` and the equivalent y translation. Clamp afterward. On each axis, a map smaller than `V` is centered; otherwise translation is limited to `[V.start + V.size − worldSize * s − margin, V.start + margin]`, with `margin = min(48 dp, V.size / 4)`. Focus stays anchored until clamping is necessary.

When `V` changes, preserve its world center and `s / fitScale`, then clamp. Running camera animation stops when insets change. Reset interpolates center/scale over 300 ms and respects disabled system animations. Locate uses minimum scales of 0.6 for halls, 0.8 for rooms, and 1.2 for boards, retains closer zoom, and flashes the selection twice.

**Hit-testing:** transform the touch into world space; test rectangles including their edges; prefer the smallest exact hit if overlapping. With no exact hit, accept the nearest rectangle within 8 screen dp using Euclidean distance; ties prefer smaller objects. Below `s = 0.35`, boards require an exact hit, while tapping area backgrounds zooms into the area. Rounded corners are decorative; hit regions are rectangular.

Moving beyond touch slop or using two fingers suppresses the final tap. After a pinch loses one finger, update the remaining pointer's drag origin to avoid a camera jump.

## State management

| Field | Meaning |
| --- | --- |
| `selectedId` | Currently inspected location, or none. |
| `interests` | Unique location IDs in insertion order. |
| `registrations` | Registered session → source location/board. |
| `filter` | Query, type/area/topic/status sets, interests-only flag. OR within groups; AND across groups and query. |
| `pendingSessionId` | Inline registration awaiting confirmation; canceled on selecting another object. |
| `sheetExpanded`, `tab`, `openFilterGroup` | Sheet level, Details/Interests/Results tab, expanded filter group. Results only exists while filtering. |

Filters do not discard selection, interests, or registration. Reset changes only the camera. Removing an interest does not cancel registration. Attendance adds the user's place (P-B: 64/80 → 65/80); taking the final place changes availability to full.

Matching IDs are recomputed on filter/interest/registration changes, outside `onDraw()`. `SearchIndex` normalizes once with NFD accent removal, `đ` → `d`, and lowercasing. ACL identifiers and session IDs are not searchable fields.

`SavedStateHandle` stores strings/string lists. Restoration removes invalid/duplicate interest IDs and invalid session references. Camera state stores the world center of `V` and `scale / fitScale`. Rotation is covered on API 26/36. Background process death (`am kill`, reopen) was checked on a physical OPPO running API 36. Camera restoration now waits until the sheet and viewport finish layout; a nine-check regression suite covers expanded and collapsed sheets, and the same suite fails on the previous APK. Registration is not durably stored after the application lifecycle ends.

## Performance

All objects share one Custom View. Paints, RectF, Path, dash effects, and shaders are reused; the vignette shader is recreated only on resize. Geometry, labels, and search data are prepared outside `onDraw()`. Offscreen objects are skipped; board codes appear above scale 0.6.

Full-state hatching uses a repeated `LinearGradient`, the dotted floor uses one `BitmapShader` draw, and side faces reuse a Path. Filtering multiplies Paint alpha instead of `saveLayer`. Badges keep a fixed screen size; selection draws last. Drawing reads cached matching IDs. Invalidation follows gesture/state/animation changes, with no idle redraw loop.

Sheet lists rebuild from state using ordinary views rather than RecyclerView. Long-list behavior is checked with 180 results and 80 interests; update frame times are unmeasured. Selecting rows retains valid scroll position; changing result filters scrolls to the top. The debug APK is approximately 6.9 MB.

**Initial emulator measurements.** Release 2.5D measurements on API 36, software SwiftShader, 1080 × 2400, density 280: 1,202 frame samples, two zoom levels, two runs each. Draw-command recording p50 was **1.76–3.81 ms**, but total frame duration p50 was **310.39–385.60 ms**; the emulator visibly stuttered. Settings also showed 97.64% janky frames with a different input method, so it is an environmental reference, not an equivalent benchmark. The results do not establish that all delay comes from emulation. Draw/total durations are not converted to FPS.

See the [method and limits](docs/TEST_PLAN.md#bản-release-25d--29112026) and [raw evidence](docs/measurements/2026-11-29-api36-release/). Earlier software-rendered emulator runs had ANRs of unresolved cause. Host-GPU measurements after the 2.5D redesign and a 250-object stress test remain outside coverage. Edited demo footage does not establish smoothness.

**Physical-device validation.** On OPPO Reno14 F 5G, Android 16/API 36 (1080 × 2372, density 480), the student reported smooth manual interaction. The corresponding release measurement window recorded **533 frames, 15 janky frames (2.81%), p50 17 ms, p90 19 ms**. Scripted-input release measurements recorded p50 20.83–21.01 ms across 1,196 samples. Input methods differ; neither duration is converted to FPS. These measurements precede the camera-restoration fix; the rendering path is unchanged. [Physical-device evidence](docs/measurements/2026-11-29-oppo/).

## Validation

Recorded checks on 29 November 2026:

| Check | Evidence and result |
| --- | --- |
| Build | `checkMapCore assembleDebug assembleDebugAndroidTest lintDebug` succeeded. |
| JVM | **11 groups / 19,041 checks:** data, areas, transforms, zoom focus, camera bounds, viewport, hit edges, filters, interests/registration. |
| Lint | **0 errors / 13 warnings** in the final local review; clean snapshot: 12 (online Gradle-version warning absent). |
| Clean-source build | GitHub clone built/ran; snapshot with seven final source files synchronized passed clean build, 75/75 tasks, 19,041 JVM checks, no `local.properties`; dependency/distribution caches were shared. |
| Main device suite | **62 checks** on API 36 and API 26: gestures, transformed selection, filters, empty results, sheet, interests/registration, Reset, Results, rotation. |
| Edge cases | **29 checks** on API 36 at font scale 1.3 and API 26 at 1.0. |
| Large fonts | **18 checks** on API 36 at font scale 2.0; long lists, both orientations, action-label clipping. |
| Physical OPPO | Main suite 62 and edge suite 29 passed before the camera fix; final camera regression suite: **9 checks passed**. |
| Process death | Final APK restored selection, filters, interests, registration, tab and sheet; map-region screenshots match after background process death. |

The [test plan](docs/TEST_PLAN.md) records 28 cases, failed attempts, repairs, evidence, and limits. Passing checks cover the tested scope; they do not resolve performance limits or establish exhaustive device coverage.

The final documentation review reran the JVM/build/lint tasks successfully: 74 tasks, 7 executed and 67 up-to-date. No adb device was connected for that review, so device results above refer to the recorded earlier runs.

<details>
<summary><strong>Run core, device, and performance checks</strong></summary>

```powershell
.\gradlew.bat checkMapCore
.\gradlew.bat assembleDebug assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation
```

The custom Instrumentation runner needs no JUnit/AndroidX Test. Connect an unlocked device/emulator with portrait natural orientation and rotation allowed. Success is `PASS: 62 device checks`; `FAIL` means failure even if adb exits 0. Dismiss covering system dialogs before retrying input errors. Screenshots go to the app's external files directory. With several devices, add `-s SERIAL` to every adb command.

```powershell
# Corner pinch, pinch-to-drag, expanded sheet, long lists (29 checks).
adb shell am instrument -w -e suite edge vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation

# Run at the desired font scales (18 checks per run).
adb shell settings put system font_scale 1.3
adb shell am instrument -w -e suite font vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation
adb shell settings put system font_scale 2.0
adb shell am instrument -w -e suite font vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation
```

Restore the original font scale afterward. Setup populates interests directly via ViewModel; it is not a measure of user interaction speed.

`perf` collects FrameMetrics/gfxinfo at two zoom levels twice each, saving CSV/reports to the app's external files directory. For release testing, sign the release APK locally with the same certificate as the test APK; keys are excluded from Git.

```powershell
adb shell am instrument -w -e suite perf vn.edu.mobile.spatialmap.test/vn.edu.mobile.spatialmap.MapSmokeInstrumentation
```

</details>

## Video demo

[Watch on YouTube](https://youtu.be/lIN6iTr8boc) — **2:34**, 2560 × 1440, student narration.

| Time | Demonstration |
| --- | --- |
| 0:05 | Focused pinch zoom, bounded pan, +/− |
| 0:29 | Select/deselect halls and boards after pan/zoom |
| 0:50 | Accent-insensitive search, dimmed nonmatches, filters, empty results |
| 1:23 | Expand/collapse sheet, Results tab, locate from a row |
| 1:39 | Interests and registration synchronized across boards in one session |
| 2:06 | Reset retaining selection/filters |
| 2:15 | Landscape/portrait rotation with retained state |

The `demo` Instrumentation suite operates the real app using one/two-pointer `MotionEvent`s; `DemoTouchOverlay` draws touch positions and the emulator records the screen. Gesture segments were accelerated in editing to compensate for software-renderer delays; pauses/app animations retain recorded speed. **The video demonstrates functionality, not real-time performance.** The student recorded narration. Background music was synthesized in code without third-party audio. Signed-out playback has not been verified in this review.

## Coursework requirements

| Requirement | Implementation / evidence | Assessment |
| --- | --- | --- |
| One Canvas, layout, visual states | 180 objects, areas/aisles/labels, four session states, separate selection | Implemented; screenshots, TC-01/02 |
| Pan, pinch, transforms, hit-testing | Bounds/scale limits, focus before clamping, inverse transform/edge checks | JVM/device checks pass within documented scope |
| Legend, search/filter, Reset | Active conditions, counts, empty/clear actions; Reset retains selection/filters | Implemented; TC-08–10/13 |
| Expandable Bottom Sheet | Two levels, scroll, locate/select, remove/Undo, synchronization | Implemented; TC-11/12/24/27/28 |
| Architecture and rotation | Separate model/state/rendering; ViewModel/SavedStateHandle; two layouts | Rotation checked on API 26/36 |
| Performance/stability | Reused resources, disclosed release measurements | Smooth manual interaction confirmed on OPPO; earlier emulator ANRs unresolved |
| Build/documentation | Wrapper, run instructions, test evidence, attribution, AI log | Required components present; latest evidence in TEST_PLAN |
| Git/video | At least seven meaningful commits over 27–29 November; 2:34 demo covers required interactions | Student-approved submission update pushed; see repository history |
| Access | Public repository and both rendered READMEs verified without GitHub sign-in | YouTube automation reached the unlisted video but was blocked by bot verification; signed-out playback remains unconfirmed |

A 250-object stress test and exhaustive device coverage remain unverified. Physical OPPO testing and final process-death restoration are now covered.

## AI agent usage log

OpenAI Codex and Claude Code (Claude Opus 5.5) supported this project. The table summarizes assignments. The [detailed log](docs/AI_LOG.md) records generated/edited code, defects/limits, validation, and student review/adjustments. The student reviewed and approved the final submission update before requesting commit/push.

| ID | Date (2026) | Agent | Assignment |
| --- | --- | --- | --- |
| AI-001 | Nov 25 | OpenAI Codex | Android Java environment and project skeleton |
| AI-002 | Nov 25 | OpenAI Codex | Coursework docs, AI log, test plan, GitHub repository |
| AI-003 | Nov 27 | OpenAI Codex | Model the student's idea: 180 locations and location–session–paper relationships |
| AI-004 | Nov 27 | Claude Code | UX, coordinates, portrait/landscape, registration flow, Q1–Q5 |
| AI-005 | Nov 27 | OpenAI Codex | Data model: 180 locations, 14 sessions, 164 posters |
| AI-006 | Nov 27 | OpenAI Codex | MapCamera, HitTester, ConferenceMapView; pan, zoom, select, Reset |
| AI-007 | Nov 27 | OpenAI Codex | CoreChecks and Instrumentation checks |
| AI-008 | Nov 28 | Claude Code | Search/filter, interests, registration, shared-state Bottom Sheet |
| AI-009 | Nov 28 | OpenAI Codex | Independent filter/Bottom Sheet review |
| AI-010 | Nov 28 | OpenAI Codex | Correct viewport for expanded sheet after student feedback |
| AI-011 | Nov 28 | Claude Code | Process death, large fonts, landscape legend, frame measurement |
| AI-012 | Nov 28–29 | Claude Code | Visual redesign; student selected 2.5D |
| AI-013 | Nov 29 | Claude Code | Conference references; 164 attributed ACL 2024 papers (CC BY 4.0) |
| AI-014 | Nov 29 | OpenAI Codex | Search/filter Results tab |
| AI-015 | Nov 29 | Claude Code | Demo automation/editing, student voiceover, synthesized music |
| AI-016 | Nov 29 | OpenAI Codex | Submission review, audit of final UI fixes/test evidence, bilingual README and docs; reviewed and approved by the student |

# The Iron Apex — Test Telemetry & UX Health Report

> **Generated At:** `2026-11-18 20:00:17 UTC`  
> **Diagnostic Status:** **🟢 STABLE** (Health Score: **84 / 100**)  
> **Total Events Analyzed:** `17` across `2` session(s)  
> **Period:** `2026-11-18T21:00:00Z` — `2026-11-18T21:45:30Z`

---

## 1. Executive Summary & Health Index

| Metric | Measured Value | Health Indicator |
|---|---|---|
| **Health Score** | `84 / 100` | 🟢 STABLE |
| **Total Crashes / Fatal Errors** | `0` | ✅ Zero |
| **Workout Completion Rate** | `50.0%` | ⚠️ High Drop-off |
| **UX Friction Events Detected** | `3` | ✅ Smooth |
| **Missing Exercises (Zero Results)** | `3` queries | 💡 Catalog expansion needed |

---

## 2. Workout Lifecycle & Funnel Analysis

$$\text{Completion Rate} = \frac{1}{2} \times 100\% = 50.0\%$$

```mermaid
flowchart TD
    Start["🏋️ Workout Started\n(2)"] --> Sets["💪 Sets Logged\n(2 sets, 1040.0 kg)"]
    Sets --> Finished["✅ Completed Successfully\n(1 | 50.0%)"]
    Start -.->|"Drop-off / Early Abort"| Cancelled["❌ Cancelled / Abandoned\n(1 | 50.0%)"]
    
    style Finished fill:#1b4332,stroke:#2d6a4f,stroke-width:2px,color:#d8f3dc
    style Cancelled fill:#49111c,stroke:#800f2f,stroke-width:2px,color:#ffccd5
```

- **Average Workout Duration:** `29.0 min`
- **Total Tonnage Logged:** `1040.0 kg` across `2` completed sets.
- **Fast Aborts (< 60s):** `1` (early cancellations indicating accidental clicks or template mismatch).

---

## 3. UX Friction & Ergonomics Hotspots

```mermaid
flowchart LR
    subgraph Friction["Identified Friction Signals"]
        Rage["⚡ Rage Taps / Rapid Clicks: 1"]
        Edits["✏️ Multi-Edited Sets (>=3 times): 1"]
        Aborts["⏱️ Fast Aborts (<60s): 1"]
    end
```

- **Multi-Edited Sets:** `1` sets were modified 3 or more times before confirmation.
  > *UX Insight:* Repeated weight/reps adjustments indicate that the initial pre-population was inaccurate or the keyboard/numpad input caused misclicks.
- **Rage Taps / Rapid Clicks:** `1` instances of burst clicking.
  > *Ergonomics Insight:* Frequent rapid clicks on checkbox or collapse button suggest perceived lag or missing visual completion feedback.

---

## 4. Exercise Catalog Search Gaps (Zero-Result Searches)

Top search queries that yielded **0 results** in `exercises_catalog.json`:

| Requested Query | Search Count | Recommended Action |
|---|---|---|
| **`z-press`** | `2` | Add to default exercise catalog with target muscle group |
| **`pendlay row`** | `1` | Add to default exercise catalog with target muscle group |

---

## 5. Crashes & Stack Trace Mapping

> ✅ **Zero crashes or fatal exceptions recorded.** The application operated with 100% stability.

---

## 6. Screen Time & Feature Adoption

### Most Visited Screens
- **`LiveWorkout`**: `12` views (Estimated active time: `0.0s`)
- **`ExercisePicker`**: `4` views (Estimated active time: `0.0s`)
- **`TemplatesList`**: `1` views (Estimated active time: `50.0s`)

### Feature Utilization
- `plate_calculator`: `1` uses
- `rest_timer`: `1` uses

---

## 7. Actionable AI Recommendations for Backlog

Based on telemetry analysis, the following tasks are recommended for `docs/tasks/BACKLOG.md`:
1. **[Ergonomics] Rapid Set Input Stepper:** Provide +/- 1kg and +/- 2.5kg quick adjustment buttons in `LiveWorkoutScreen.kt` to eliminate multi-tap text field editing.
2. **[Catalog] Expand Exercises Catalog:** Add missing exercises (`z-press`, `pendlay row`) to `exercises_catalog.json`.
3. **[Retention] Workout Recovery & Confirmation:** Add 'Are you sure?' confirmation dialog before discarding an active workout session in `WorkoutViewModel.kt`.

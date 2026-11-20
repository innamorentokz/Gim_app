# The Iron Apex — Test Telemetry & UX Health Report

> **Generated At:** `2026-11-20 13:13:34 UTC`  
> **Diagnostic Status:** **🟢 STABLE** (Health Score: **93 / 100**)  
> **Total Events Analyzed:** `68` across `4` session(s)  
> **Period:** `2026-11-18T20:27:14Z` — `2026-11-20T12:47:10Z`

---

## 1. Executive Summary & Health Index

| Metric | Measured Value | Health Indicator |
|---|---|---|
| **Health Score** | `93 / 100` | 🟢 STABLE |
| **Total Crashes / Fatal Errors** | `0` | ✅ Zero |
| **Workout Completion Rate** | `25.0%` | ⚠️ High Drop-off |
| **UX Friction Events Detected** | `1` | ✅ Smooth |
| **Missing Exercises (Zero Results)** | `0` queries | ✅ Complete |

---

## 2. Workout Lifecycle & Funnel Analysis

$$\text{Completion Rate} = \frac{1}{4} \times 100\% = 25.0\%$$

```mermaid
flowchart TD
    Start["🏋️ Workout Started\n(4)"] --> Sets["💪 Sets Logged\n(10 sets, 5727.5 kg)"]
    Sets --> Finished["✅ Completed Successfully\n(1 | 25.0%)"]
    Start -.->|"Drop-off / Early Abort"| Cancelled["❌ Cancelled / Abandoned\n(1 | 25.0%)"]
    
    style Finished fill:#1b4332,stroke:#2d6a4f,stroke-width:2px,color:#d8f3dc
    style Cancelled fill:#49111c,stroke:#800f2f,stroke-width:2px,color:#ffccd5
```

- **Average Workout Duration:** `240.0 min`
- **Total Tonnage Logged:** `5727.5 kg` across `10` completed sets.
- **Fast Aborts (< 60s):** `0` (early cancellations indicating accidental clicks or template mismatch).

---

## 3. UX Friction & Ergonomics Hotspots

```mermaid
flowchart LR
    subgraph Friction["Identified Friction Signals"]
        Rage["⚡ Rage Taps / Rapid Clicks: 0"]
        Edits["✏️ Multi-Edited Sets (>=3 times): 1"]
        Aborts["⏱️ Fast Aborts (<60s): 0"]
    end
```

- **Multi-Edited Sets:** `1` sets were modified 3 or more times before confirmation.
  > *UX Insight:* Repeated weight/reps adjustments indicate that the initial pre-population was inaccurate or the keyboard/numpad input caused misclicks.
- **Rage Taps / Rapid Clicks:** `0` instances of burst clicking.
  > *Ergonomics Insight:* Frequent rapid clicks on checkbox or collapse button suggest perceived lag or missing visual completion feedback.

---

## 4. Exercise Catalog Search Gaps (Zero-Result Searches)

Top search queries that yielded **0 results** in `exercises_catalog.json`:

> ✅ **Zero search gaps detected.** All user queries matched existing exercises in the database.

---

## 5. Crashes & Stack Trace Mapping

> ✅ **Zero crashes or fatal exceptions recorded.** The application operated with 100% stability.

---

## 6. Screen Time & Feature Adoption

### Most Visited Screens
- **`LiveWorkout`**: `37` views (Estimated active time: `0.0s`)
- **`templates_list`**: `15` views (Estimated active time: `155.1s`)
- **`live_workout`**: `5` views (Estimated active time: `1804.8s`)
- **`analytics`**: `2` views (Estimated active time: `43.9s`)
- **`template_editor/{templateId}`**: `2` views (Estimated active time: `21.9s`)
- **`equipment_settings`**: `2` views (Estimated active time: `5.3s`)
- **`workout_history`**: `1` views (Estimated active time: `1.6s`)
- **`exercise_picker?target={target}`**: `1` views (Estimated active time: `1.1s`)

### Feature Utilization
- `rest_timer`: `10` uses

---

## 7. Actionable AI Recommendations for Backlog

Based on telemetry analysis, the following tasks are recommended for `docs/tasks/BACKLOG.md`:
1. **[Ergonomics] Rapid Set Input Stepper:** Provide +/- 1kg and +/- 2.5kg quick adjustment buttons in `LiveWorkoutScreen.kt` to eliminate multi-tap text field editing.
